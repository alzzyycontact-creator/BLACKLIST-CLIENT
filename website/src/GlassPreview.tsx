import { useEffect, useRef, useState } from "react";
import * as THREE from "three";
import { OrbitControls } from "three/addons/controls/OrbitControls.js";
import { RoundedBoxGeometry } from "three/addons/geometries/RoundedBoxGeometry.js";

export interface ViewerLabels {
  help: string;
  reset: string;
  zoomIn: string;
  zoomOut: string;
  unavailable: string;
  material: string;
  smooth: string;
  frosted: string;
  rotateLeft: string;
  rotateRight: string;
}
/** Interactive web material study, not the Minecraft Glass renderer or a gameplay capture. */
export default function GlassPreview({
  mode,
  label,
  labels,
}: {
  mode: "hands" | "body";
  label: string;
  labels: ViewerLabels;
}) {
  const mount = useRef<HTMLDivElement>(null),
    active = useRef(mode),
    frost = useRef(0.05);
  const [failed, setFailed] = useState(false),
    [roughness, setRoughness] = useState(0.05);
  useEffect(() => {
    active.current = mode;
    mount.current?.dispatchEvent(new Event("modelchange"));
  }, [mode]);
  const command = (value: string) =>
    mount.current?.dispatchEvent(
      new CustomEvent("viewercommand", { detail: value }),
    );
  useEffect(() => {
    const host = mount.current!;
    let renderer: THREE.WebGLRenderer | undefined,
      controls: OrbitControls | undefined,
      group: THREE.Group | undefined,
      frame = 0,
      visible = true,
      stopped = false;
    let resize: ResizeObserver | undefined,
      observer: IntersectionObserver | undefined;
    const disposables: { dispose: () => void }[] = [];
    const cleanups: (() => void)[] = [];
    try {
      // Alpha renderer: the section's CSS radial gradient is the backdrop,
      // so the glass picks up the page's purple ambience instead of flat black.
      renderer = new THREE.WebGLRenderer({
        antialias: true,
        alpha: true,
        preserveDrawingBuffer: true,
        powerPreference: "low-power",
      });
      renderer.setPixelRatio(Math.min(devicePixelRatio, 2));
      renderer.setClearColor(0x000000, 0);
      renderer.toneMapping = THREE.ACESFilmicToneMapping;
      renderer.toneMappingExposure = 1.12;
      const canvas = renderer.domElement;
      canvas.tabIndex = 0;
      canvas.setAttribute("role", "img");
      host.appendChild(canvas);
      const scene = new THREE.Scene(),
        camera = new THREE.PerspectiveCamera(38, 1, 0.1, 100);
      const pmrem = new THREE.PMREMGenerator(renderer);
      const envScene = new THREE.Scene();
      envScene.background = new THREE.Color("#0a0614");
      const softbox = (
        color: string,
        intensity: number,
        w: number,
        h: number,
        pos: [number, number, number],
      ) => {
        const mat = new THREE.MeshBasicMaterial({
          color: new THREE.Color(color).multiplyScalar(intensity),
        });
        const mesh = new THREE.Mesh(new THREE.PlaneGeometry(w, h), mat);
        mesh.position.set(...pos);
        mesh.lookAt(0, 1, 0);
        envScene.add(mesh);
        disposables.push(mat, mesh.geometry);
      };
      softbox("#ffffff", 9, 6, 3, [0, 6, 2]); // ust softbox
      softbox("#9b5cff", 5, 5, 4, [-6, 2, -2]); // mor sol
      softbox("#6fc4ff", 4, 4, 3, [6, 1.5, -1]); // camgobegi sag arka
      softbox("#ffffff", 2.4, 5, 2, [0, 1, 7]); // onde dolgu seridi
      const environment = pmrem.fromScene(envScene, 0.04);
      scene.environment = environment.texture;
      disposables.push(environment);
      pmrem.dispose();
      // Arka plan kuresi: iletim (transmission) gecisi bunu kirar; cam,
      // koyu ama renkli bir ortam gorur ve plastik gibi durmaz.
      const backdropCanvas = document.createElement("canvas");
      backdropCanvas.width = backdropCanvas.height = 512;
      const bctx = backdropCanvas.getContext("2d")!;
      const bg = bctx.createLinearGradient(0, 0, 0, 512);
      bg.addColorStop(0, "#1d0a3d");
      bg.addColorStop(0.42, "#5b2ea6");
      bg.addColorStop(0.65, "#3d1a73");
      bg.addColorStop(1, "#0d0520");
      bctx.fillStyle = bg;
      bctx.fillRect(0, 0, 512, 512);
      const glow = bctx.createRadialGradient(256, 205, 10, 256, 205, 270);
      glow.addColorStop(0, "rgba(190,150,255,0.8)");
      glow.addColorStop(0.5, "rgba(150,100,255,0.38)");
      glow.addColorStop(1, "rgba(0,0,0,0)");
      bctx.fillStyle = glow;
      bctx.fillRect(0, 0, 512, 512);
      const backdropTexture = new THREE.CanvasTexture(backdropCanvas);
      backdropTexture.colorSpace = THREE.SRGBColorSpace;
      const backdrop = new THREE.Mesh(
        new THREE.SphereGeometry(40, 32, 16),
        new THREE.MeshBasicMaterial({ map: backdropTexture, side: THREE.BackSide }),
      );
      scene.add(backdrop);
      disposables.push(
        backdropTexture,
        backdrop.geometry,
        backdrop.material as THREE.Material,
      );
      // Havada hafif toz zerrecikleri: derinlik hissi icin.
      const moteCount = 140;
      const motePositions = new Float32Array(moteCount * 3);
      for (let i = 0; i < moteCount; i++) {
        const r = 1.2 + Math.random() * 2.6,
          a = Math.random() * Math.PI * 2;
        motePositions[i * 3] = Math.cos(a) * r;
        motePositions[i * 3 + 1] = Math.random() * 2.6;
        motePositions[i * 3 + 2] = Math.sin(a) * r;
      }
      const moteGeometry = new THREE.BufferGeometry();
      moteGeometry.setAttribute(
        "position",
        new THREE.BufferAttribute(motePositions, 3),
      );
      const motes = new THREE.Points(
        moteGeometry,
        new THREE.PointsMaterial({
          color: "#caa6ff",
          size: 0.02,
          transparent: true,
          opacity: 0.5,
          depthWrite: false,
          blending: THREE.AdditiveBlending,
        }),
      );
      scene.add(motes);
      disposables.push(moteGeometry, motes.material as THREE.Material);
      scene.add(new THREE.HemisphereLight("#e8daff", "#2d164a", 0.9));
      const keyLight = new THREE.DirectionalLight("#efe0ff", 3.2);
      keyLight.position.set(3, 5, 4);
      scene.add(keyLight);
      const rim = new THREE.PointLight("#9b5cff", 30, 20);
      rim.position.set(-3.5, 2.5, -3);
      scene.add(rim);
      const fill = new THREE.PointLight("#b18cff", 5, 16);
      fill.position.set(3.5, 1, 2.5);
      scene.add(fill);
      const cool = new THREE.PointLight("#6fc4ff", 18, 20);
      cool.position.set(3.5, 2.2, -3.5);
      scene.add(cool);
      group = new THREE.Group();
      scene.add(group);
      // Fake glass tuned for a dark backdrop: low base opacity + strong
      // environment reflections read as glass; transmission on an empty
      // scene only produced dark, muddy plastic. Roughness (the material
      // slider) naturally blurs the reflections when frosted.
      const glass = new THREE.MeshPhysicalMaterial({
        color: "#ffffff",
        metalness: 0,
        roughness: frost.current,
        transmission: 1,
        thickness: 0.12,
        ior: 1.45,
        clearcoat: 1,
        clearcoatRoughness: 0.05,
        envMapIntensity: 1.6,
        specularIntensity: 1.15,
        iridescence: 0.18,
        iridescenceIOR: 1.3,
        attenuationColor: new THREE.Color("#e9dcff"),
        attenuationDistance: 4.5,
      });
      // Additive fresnel shell (FrontSide, ~1.5% larger): violet rim light
      // at grazing angles only, without the blueprint look of line outlines.
      const shellMaterial = new THREE.ShaderMaterial({
        uniforms: {
          uColor: { value: new THREE.Color("#b98cff") },
          uStrength: { value: 0.55 },
        },
        vertexShader: `
          varying vec3 vNormal;
          void main() {
            vNormal = normalize(normalMatrix * normal);
            gl_Position = projectionMatrix * modelViewMatrix * vec4(position, 1.0);
          }`,
        fragmentShader: `
          varying vec3 vNormal;
          uniform vec3 uColor;
          uniform float uStrength;
          void main() {
            float intensity = pow(clamp(0.72 - dot(vNormal, vec3(0.0, 0.0, 1.0)), 0.0, 1.0), 3.0);
            gl_FragColor = vec4(uColor, 1.0) * intensity * uStrength;
          }`,
        side: THREE.FrontSide,
        blending: THREE.AdditiveBlending,
        transparent: true,
        depthWrite: false,
      });
      disposables.push(glass, shellMaterial);
      function disposeGroupGeometry() {
        group!.traverse((child) => {
          if (child instanceof THREE.Mesh) child.geometry.dispose();
        });
        group!.clear();
      }
      function part(
        w: number,
        h: number,
        d: number,
        x: number,
        y: number,
        z: number,
        rx = 0,
        ry = 0,
        rz = 0,
      ) {
        const radius = THREE.MathUtils.clamp(Math.min(w, h, d) * 0.1, 0.015, 0.06);
        const geometry = new RoundedBoxGeometry(w, h, d, 3, radius);
        const block = new THREE.Group(),
          mesh = new THREE.Mesh(geometry, glass),
          shell = new THREE.Mesh(geometry, shellMaterial);
        mesh.renderOrder = 2;
        shell.renderOrder = 3;
        shell.scale.setScalar(1.015);
        block.add(mesh, shell);
        block.position.set(x, y, z);
        block.rotation.set(rx, ry, rz);
        group!.add(block);
      }
      function limb(x: number, y: number, z: number, rx: number, ry: number, rz: number) {
        const arm = new THREE.Group();
        const addPiece = (
          w: number, h: number, d: number,
          px: number, py: number, pz: number, prx = 0,
        ) => {
          const geo = new RoundedBoxGeometry(w, h, d, 3, 0.03);
          const mesh = new THREE.Mesh(geo, glass);
          mesh.position.set(px, py, pz);
          mesh.rotation.x = prx;
          mesh.renderOrder = 2;
          const shell = new THREE.Mesh(geo, shellMaterial);
          shell.position.copy(mesh.position);
          shell.rotation.x = prx;
          shell.scale.setScalar(1.015);
          shell.renderOrder = 3;
          arm.add(mesh, shell);
        };
        addPiece(0.28, 0.85, 0.3, 0, 0.425, 0); // on kol
        addPiece(0.37, 0.37, 0.37, 0, 1.02, 0.02); // yumruk
        // Dort parmak: yumruk ucundan kameraya dogru kivrik.
        for (let i = 0; i < 4; i++) {
          addPiece(0.065, 0.22, 0.065, (i - 1.5) * 0.085, 1.18, 0.16, -0.5);
        }
        // Bas parmak: ic kenarda.
        const thumbSide = x < 0 ? 1 : -1;
        addPiece(0.07, 0.2, 0.07, thumbSide * 0.2, 1.04, 0.12, -0.35);
        arm.position.set(x, y, z);
        arm.rotation.set(rx, ry, rz);
        group!.add(arm);
      }
      // Soft contact shadow: radial-gradient blob instead of a hard disc.
      const shadowCanvas = document.createElement("canvas");
      shadowCanvas.width = shadowCanvas.height = 256;
      const shadowCtx = shadowCanvas.getContext("2d")!;
      const gradient = shadowCtx.createRadialGradient(128, 128, 8, 128, 128, 128);
      gradient.addColorStop(0, "rgba(0,0,0,0.55)");
      gradient.addColorStop(0.55, "rgba(0,0,0,0.28)");
      gradient.addColorStop(1, "rgba(0,0,0,0)");
      shadowCtx.fillStyle = gradient;
      shadowCtx.fillRect(0, 0, 256, 256);
      const shadowTexture = new THREE.CanvasTexture(shadowCanvas),
        shadowGeometry = new THREE.PlaneGeometry(2.4, 2.4),
        shadowMaterial = new THREE.MeshBasicMaterial({
          map: shadowTexture,
          transparent: true,
          depthWrite: false,
        });
      const shadow = new THREE.Mesh(shadowGeometry, shadowMaterial);
      shadow.rotation.x = -Math.PI / 2;
      shadow.position.y = 0.001;
      shadow.renderOrder = 1;
      scene.add(shadow);
      disposables.push(shadowTexture, shadowGeometry, shadowMaterial);
      const ringGeometry = new THREE.RingGeometry(0.82, 0.865, 96),
        ringMaterial = new THREE.MeshBasicMaterial({
          color: "#9b5cff",
          transparent: true,
          opacity: 0.35,
          depthWrite: false,
        });
      const ring = new THREE.Mesh(ringGeometry, ringMaterial);
      ring.rotation.x = -Math.PI / 2;
      ring.position.y = 0.002;
      ring.renderOrder = 1;
      scene.add(ring);
      disposables.push(ringGeometry, ringMaterial);
      controls = new OrbitControls(camera, canvas);
      controls.enablePan = false;
      controls.enableDamping = false;
      controls.minDistance = 2.2;
      controls.maxDistance = 11;
      controls.maxPolarAngle = Math.PI * 0.85;
      controls.minPolarAngle = 0.13;
      controls.rotateSpeed = 0.7;
      controls.zoomSpeed = 0.7;
      // Let normal page scrolling continue; zoom is provided by explicit buttons and touch pinch.
      const stopWheel = (event: WheelEvent) => {
        if (document.activeElement !== canvas) event.stopImmediatePropagation();
      };
      canvas.addEventListener("wheel", stopWheel, { capture: true });
      cleanups.push(() =>
        canvas.removeEventListener("wheel", stopWheel, { capture: true }),
      );
      const render = () => {
        if (stopped || !renderer) return;
        glass.roughness = frost.current;
                renderer.render(scene, camera);
        canvas.dataset.ready = "true";
        canvas.dataset.mode = active.current;
        canvas.dataset.camera = camera.position
          .toArray()
          .map((n) => n.toFixed(3))
          .join(",");
      };
      const reset = () => {
        if (active.current === "body") {
          camera.position.set(2.05, 1.6, 3.9);
          controls!.target.set(0, 1.02, 0);
        } else {
          camera.position.set(0, 0.85, 4.2);
          controls!.target.set(0, 0.25, 0.2);
        }
        controls!.update();
        render();
      };
      const rebuild = () => {
        disposeGroupGeometry();
        shadow.visible = ring.visible = active.current === "body";
        if (active.current === "body") {
          // Minecraft player proportions (head/torso/arm/leg ratios), small
          // gaps so limbs read as separate glass pieces.
          part(0.5, 0.5, 0.5, 0, 1.75, 0); // head
          part(0.5, 0.78, 0.27, 0, 1.09, 0); // torso
          part(0.25, 0.78, 0.27, -0.4, 1.09, 0, 0, 0, -0.045); // left arm
          part(0.25, 0.78, 0.27, 0.4, 1.09, 0, 0, 0, 0.045); // right arm
          part(0.24, 0.7, 0.27, -0.14, 0.35, 0); // left leg
          part(0.24, 0.7, 0.27, 0.14, 0.35, 0); // right leg
        } else {
          // First-person style: each arm is one hierarchy (forearm + fist
          // on the same axis) reaching from the lower corners toward the
          // viewer; rz signs tilt the fists toward the centre.
          limb(-1.0, -0.62, -0.15, 0.8, 0, -0.38);
          limb(1.0, -0.62, -0.15, 0.8, 0, 0.38);
        }
        reset();
      };
      const rotate = (delta: number) => {
        const offset = camera.position.clone().sub(controls!.target);
        offset.applyAxisAngle(new THREE.Vector3(0, 1, 0), delta);
        camera.position.copy(controls!.target).add(offset);
        controls!.update();
        render();
      };
      const onCommand = (event: Event) => {
        const value = (event as CustomEvent<string>).detail;
        if (value === "reset") reset();
        else if (value === "left" || value === "right")
          rotate(value === "left" ? 0.35 : -0.35);
        else {
          const offset = camera.position.clone().sub(controls!.target);
          offset.multiplyScalar(value === "in" ? 0.85 : 1.18);
          offset.setLength(THREE.MathUtils.clamp(offset.length(), 2.2, 11));
          camera.position.copy(controls!.target).add(offset);
          controls!.update();
          render();
        }
      };
      const key = (event: KeyboardEvent) => {
        const map: Record<string, string> = {
          ArrowLeft: "left",
          ArrowRight: "right",
          "+": "in",
          "=": "in",
          "-": "out",
          Home: "reset",
        };
        if (map[event.key]) {
          event.preventDefault();
          onCommand(
            new CustomEvent("viewercommand", { detail: map[event.key] }),
          );
        }
      };
      canvas.addEventListener("keydown", key);
      host.addEventListener("modelchange", rebuild);
      host.addEventListener("viewercommand", onCommand);
      controls.addEventListener("change", render);
      const lost = (event: Event) => {
        event.preventDefault();
        stopped = true;
        setFailed(true);
        cancelAnimationFrame(frame);
      };
      canvas.addEventListener("webglcontextlost", lost);
      cleanups.push(() => {
        canvas.removeEventListener("keydown", key);
        host.removeEventListener("modelchange", rebuild);
        host.removeEventListener("viewercommand", onCommand);
        canvas.removeEventListener("webglcontextlost", lost);
        controls?.removeEventListener("change", render);
      });
      resize = new ResizeObserver(() => {
        const w = Math.max(260, host.clientWidth),
          h = Math.round(w / 0.98);
        renderer!.setSize(w, h, false);
        camera.aspect = w / h;
        camera.updateProjectionMatrix();
        render();
      });
      resize.observe(host);
      observer = new IntersectionObserver(
        (entries) => {
          visible = entries[0].isIntersecting;
        },
        { rootMargin: "100px" },
      );
      observer.observe(host);
      let lastRoughness = frost.current;
      const loop = () => {
        if (stopped) return;
        if (visible && !document.hidden && lastRoughness !== frost.current) {
          lastRoughness = frost.current;
          render();
        }
        frame = requestAnimationFrame(loop);
      };
      rebuild();
      frame = requestAnimationFrame(loop);
    } catch {
      setFailed(true);
    }
    return () => {
      stopped = true;
      cancelAnimationFrame(frame);
      resize?.disconnect();
      observer?.disconnect();
      cleanups.forEach((fn) => fn());
      controls?.dispose();
      group?.traverse((child) => {
        if (child instanceof THREE.Mesh) child.geometry.dispose();
      });
      disposables.forEach((item) => item.dispose());
      renderer?.dispose();
      renderer?.domElement.remove();
    };
  }, []);
  useEffect(() => {
    const node = mount.current?.querySelector("canvas");
    node?.setAttribute("aria-label", label);
  }, [label, failed]);
  return (
    <div className="glass-viewer">
      <div className="glass-canvas-host" ref={mount}>
        {failed && (
          <p className="viewer-unavailable" role="status">
            {labels.unavailable}
          </p>
        )}
      </div>
      <div className="viewer-controls">
        <span>{labels.help}</span>
        <div>
          <button
            onClick={() => command("left")}
            aria-label={labels.rotateLeft}
          >
            ↶
          </button>
          <button
            onClick={() => command("right")}
            aria-label={labels.rotateRight}
          >
            ↷
          </button>
          <button onClick={() => command("in")} aria-label={labels.zoomIn}>
            +
          </button>
          <button onClick={() => command("out")} aria-label={labels.zoomOut}>
            −
          </button>
          <button onClick={() => command("reset")}>{labels.reset}</button>
        </div>
      </div>
      <label className="material-control">
        <span>{labels.material}</span>
        <small>{labels.smooth}</small>
        <input
          aria-label={labels.material}
          type="range"
          min="0.02"
          max="0.7"
          step="0.01"
          value={roughness}
          onChange={(e) => {
            const v = Number(e.target.value);
            frost.current = v;
            setRoughness(v);
          }}
        />
        <small>{labels.frosted}</small>
      </label>
    </div>
  );
}
