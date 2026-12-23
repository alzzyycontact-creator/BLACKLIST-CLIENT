import { useEffect, useRef, useState } from "react";
import type { ViewerLabels } from "./GlassPreview";
import fragment from "./shader-sky.frag?raw";
const colors = [
  [
    [0.55, 0.05, 0.65],
    [0.05, 0.35, 1],
  ],
  [
    [1, 1, 1],
    [0.78, 0.88, 1],
  ],
  [
    [0.1, 1, 0.45],
    [0.7, 0.2, 0.9],
  ],
  [
    [0.55, 0.6, 1],
    [1, 0.75, 0.5],
  ],
  [
    [0.95, 0.2, 0.75],
    [1, 0.55, 0.2],
  ],
  [
    [0.45, 0.3, 0.95],
    [1, 0.5, 0.35],
  ],
  [
    [0.7, 0.25, 1],
    [0.15, 0.55, 0.75],
  ],
];
/** Actual client sky functions in a WebGL2 viewer; not a Minecraft recording. */
export default function SkyPreview({
  sky,
  label,
  labels,
}: {
  sky: number;
  label: string;
  labels: ViewerLabels;
}) {
  const canvas = useRef<HTMLCanvasElement>(null),
    current = useRef(sky);
  const [failed, setFailed] = useState(false);
  useEffect(() => {
    current.current = sky;
    canvas.current?.dispatchEvent(new Event("skychange"));
  }, [sky]);
  useEffect(() => {
    const node = canvas.current!;
    const gl = node.getContext("webgl2", {
      alpha: false,
      antialias: false,
      preserveDrawingBuffer: true,
    });
    if (!gl) {
      setFailed(true);
      return;
    }
    const resources: WebGLShader[] = [];
    const compile = (type: number, source: string) => {
      const shader = gl.createShader(type)!;
      resources.push(shader);
      gl.shaderSource(shader, source);
      gl.compileShader(shader);
      if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS))
        throw new Error("shader_compile_failed");
      return shader;
    };
    let program: WebGLProgram | null = null,
      frame = 0,
      visible = true,
      last = 0,
      time = 18;
    const reduced = matchMedia("(prefers-reduced-motion: reduce)").matches;
    let observer: IntersectionObserver | undefined;
    let stopped = false;
    try {
      const vert = compile(
        gl.VERTEX_SHADER,
        `#version 300 es
out vec2 texCoord;
void main(){ vec2 p=vec2(float((gl_VertexID<<1)&2),float(gl_VertexID&2));texCoord=p;gl_Position=vec4(p*2.0-1.0,0.0,1.0); }`,
      );
      const frag = compile(gl.FRAGMENT_SHADER, fragment);
      program = gl.createProgram()!;
      gl.attachShader(program, vert);
      gl.attachShader(program, frag);
      gl.linkProgram(program);
      if (!gl.getProgramParameter(program, gl.LINK_STATUS))
        throw new Error("shader_link_failed");
      gl.useProgram(program);
      const params = gl.getUniformLocation(program, "Params"),
        colA = gl.getUniformLocation(program, "ColA"),
        colB = gl.getUniformLocation(program, "ColB"),
        extra = gl.getUniformLocation(program, "Extra"),
        aspect = gl.getUniformLocation(program, "Aspect"),
        camera = gl.getUniformLocation(program, "Camera");
      const view = { yaw: 0, pitch: 0.3, fov: 1.25 };
      const draw = () => {
        if (stopped) return;
        const w = Math.min(800, Math.max(280, Math.round(node.clientWidth))),
          h = Math.round(w / 1.77);
        if (node.width !== w || node.height !== h) {
          node.width = w;
          node.height = h;
        }
        gl.viewport(0, 0, w, h);
        gl.useProgram(program);
        const index = current.current,
          [a, b] = colors[index];
        gl.uniform4f(params, time, 5, 1, 0.3);
        gl.uniform4f(colA, a[0], a[1], a[2], 1);
        gl.uniform4f(colB, b[0], b[1], b[2], index);
        gl.uniform4f(extra, 1, 0.5, 0, 0);
        gl.uniform1f(aspect, w / h);
        gl.uniform3f(camera, view.yaw, view.pitch, view.fov);
        node.dataset.yaw = String(view.yaw);
        node.dataset.pitch = String(view.pitch);
        node.dataset.fov = String(view.fov);
        gl.drawArrays(gl.TRIANGLES, 0, 3);
        node.dataset.ready = "true";
        node.dataset.sky = String(index);
      };
      const loop = (at: number) => {
        if (stopped) return;
        if (visible && !document.hidden && at - last > 80) {
          time += at - last < 250 ? (at - last) / 1000 : 0.08;
          last = at;
          draw();
        }
        frame = requestAnimationFrame(loop);
      };
      draw();
      if (!reduced) frame = requestAnimationFrame(loop);
      observer = new IntersectionObserver(
        (entries) => {
          visible = entries[0].isIntersecting;
        },
        { rootMargin: "100px" },
      );
      observer.observe(node);
      let pointer: number | null = null,
        lastX = 0,
        lastY = 0;
      const down = (event: PointerEvent) => {
        pointer = event.pointerId;
        lastX = event.clientX;
        lastY = event.clientY;
        node.setPointerCapture(event.pointerId);
        node.focus({ preventScroll: true });
      };
      const move = (event: PointerEvent) => {
        if (pointer !== event.pointerId) return;
        view.yaw -=
          ((event.clientX - lastX) / Math.max(node.clientWidth, 1)) *
          Math.PI *
          2;
        view.pitch = Math.max(
          -1.5,
          Math.min(
            1.5,
            view.pitch +
              ((event.clientY - lastY) / Math.max(node.clientHeight, 1)) *
                Math.PI,
          ),
        );
        lastX = event.clientX;
        lastY = event.clientY;
        draw();
      };
      const up = (event: PointerEvent) => {
        if (pointer === event.pointerId) {
          pointer = null;
          if (node.hasPointerCapture(event.pointerId))
            node.releasePointerCapture(event.pointerId);
        }
      };
      const command = (event: Event) => {
        const value = (event as CustomEvent<string>).detail;
        if (value === "reset") {
          view.yaw = 0;
          view.pitch = 0.3;
          view.fov = 1.25;
        } else if (value === "in" || value === "out")
          view.fov = Math.max(
            0.45,
            Math.min(2.2, view.fov * (value === "in" ? 1.15 : 0.87)),
          );
        else if (value === "up" || value === "down")
          view.pitch = Math.max(
            -1.5,
            Math.min(1.5, view.pitch + (value === "up" ? 0.2 : -0.2)),
          );
        else view.yaw += value === "left" ? 0.35 : -0.35;
        draw();
      };
      const key = (event: KeyboardEvent) => {
        const map: Record<string, string> = {
          ArrowLeft: "left",
          ArrowRight: "right",
          ArrowUp: "up",
          ArrowDown: "down",
          "+": "in",
          "=": "in",
          "-": "out",
          Home: "reset",
        };
        if (map[event.key]) {
          event.preventDefault();
          command(new CustomEvent("viewercommand", { detail: map[event.key] }));
        }
      };
      const wheel = (event: WheelEvent) => {
        if (document.activeElement !== node) return;
        event.preventDefault();
        command(
          new CustomEvent("viewercommand", {
            detail: event.deltaY < 0 ? "in" : "out",
          }),
        );
      };
      node.addEventListener("pointerdown", down);
      node.addEventListener("pointermove", move);
      node.addEventListener("pointerup", up);
      node.addEventListener("pointercancel", up);
      node.addEventListener("keydown", key);
      node.addEventListener("viewercommand", command);
      node.addEventListener("wheel", wheel, { passive: false });
      const resize = new ResizeObserver(() => draw());
      resize.observe(node);
      const redraw = () => draw();
      node.addEventListener("skychange", redraw);
      const lost = (event: Event) => {
        event.preventDefault();
        setFailed(true);
        stopped = true;
        cancelAnimationFrame(frame);
      };
      node.addEventListener("webglcontextlost", lost);
      return () => {
        stopped = true;
        cancelAnimationFrame(frame);
        observer?.disconnect();
        resize.disconnect();
        node.removeEventListener("skychange", redraw);
        node.removeEventListener("webglcontextlost", lost);
        node.removeEventListener("pointerdown", down);
        node.removeEventListener("pointermove", move);
        node.removeEventListener("pointerup", up);
        node.removeEventListener("pointercancel", up);
        node.removeEventListener("keydown", key);
        node.removeEventListener("viewercommand", command);
        node.removeEventListener("wheel", wheel);
        gl.deleteProgram(program);
        resources.forEach((shader) => gl.deleteShader(shader));
      };
    } catch {
      stopped = true;
      cancelAnimationFrame(frame);
      observer?.disconnect();
      if (program) gl.deleteProgram(program);
      resources.forEach((shader) => gl.deleteShader(shader));
      setFailed(true);
    }
  }, []);
  const command = (value: string) =>
    canvas.current?.dispatchEvent(
      new CustomEvent("viewercommand", { detail: value }),
    );
  return (
    <div className="sky-viewer">
      <div className="shader-preview">
        {failed ? (
          <p className="viewer-unavailable" role="status">
            {labels.unavailable}
          </p>
        ) : (
          <canvas ref={canvas} tabIndex={0} role="img" aria-label={label} />
        )}
      </div>
      <div className="viewer-controls">
        <span>{labels.help}</span>
        <div>
          <button
            aria-label={labels.rotateLeft}
            onClick={() => command("left")}
          >
            ↶
          </button>
          <button
            aria-label={labels.rotateRight}
            onClick={() => command("right")}
          >
            ↷
          </button>
          <button aria-label={labels.zoomIn} onClick={() => command("in")}>
            +
          </button>
          <button aria-label={labels.zoomOut} onClick={() => command("out")}>
            −
          </button>
          <button onClick={() => command("reset")}>{labels.reset}</button>
        </div>
      </div>
    </div>
  );
}
