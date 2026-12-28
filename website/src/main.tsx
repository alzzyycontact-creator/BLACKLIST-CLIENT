import React, { useEffect, useRef, useState, lazy, Suspense } from "react";
import { createRoot } from "react-dom/client";
import {
  ArrowDown,
  ArrowUpRight,
  ArrowRight,
  ChevronLeft,
  ChevronRight,
  X,
  Menu,
  Download,
  Check,
  LoaderCircle,
  RefreshCw,
  LogOut,
  Expand,
  AlertCircle,
  ShieldCheck,
  Zap,
  Eye,
  Sparkles,
  Bot,
  Layers,
} from "lucide-react";

const FEATURE_ICONS = [Layers, ShieldCheck, Eye, Zap, Bot, Sparkles];
import {
  copy,
  detectLanguage,
  initialLanguage,
  type LanguageChoice,
} from "./i18n";
import SkyPreview from "./SkyPreview";
import PromoFilm from "./PromoFilm";
import "./style.css";

const GlassPreview = lazy(() => import("./GlassPreview"));

type Release = {
  channel: "free" | "plus";
  version: string;
  size: number;
  sha256: string;
};
type Catalog = {
  releases: Release[];
  discordConfigured: boolean;
  inviteUrl: string | null;
  checkoutEnabled: boolean;
  tiers?: { id: string; enabled: boolean }[];
};
type Account = {
  id: string;
  username: string;
  avatar: string | null;
  membership: string;
  cooldownUntil: number;
  observedAt: number;
  plan: string;
};
type Overlay =
  | "account"
  | "vip"
  | "license"
  | "privacy"
  | "terms"
  | { image: string; title: string }
  | null;
class ApiFailure extends Error {
  constructor(public code: string) {
    super(code);
  }
}
async function api<T>(
  path: string,
  method = "GET",
  body?: unknown,
): Promise<T> {
  const response = await fetch(path, {
    method,
    credentials: "same-origin",
    headers: body ? { "Content-Type": "application/json" } : {},
    body: body ? JSON.stringify(body) : undefined,
  });
  const value = (await response.json().catch(() => null)) as
    (T & { error?: string }) | null;
  if (!response.ok) throw new ApiFailure(value?.error || "service_unavailable");
  return value as T;
}
function Logo({ footer = false }: { footer?: boolean }) {
  return (
    <a
      href="#"
      className={`brand ${footer ? "footer-brand" : ""}`}
      aria-label="BlackList"
    >
      <img src="/brand/blacklist.png" alt="" />
      <span>
        BLACKLIST<small>VIP LOADER</small>
      </span>
    </a>
  );
}
const skyScenes = [
  { name: "Nebula", file: "nebula", number: "01" },
  { name: "Lines", file: "lines", number: "02" },
  { name: "Aurora", file: "aurora", number: "03" },
  { name: "Galaxy", file: "galaxy", number: "04" },
  { name: "Synthwave", file: "synthwave", number: "05" },
  { name: "Twilight", file: "twilight", number: "06" },
  { name: "Void Rift", file: "void-rift", number: "07" },
];
function App() {
  const [choice, setChoice] = useState<LanguageChoice>(initialLanguage);
  const [browserLanguage, setBrowserLanguage] = useState(detectLanguage);
  const lang = choice === "auto" ? browserLanguage : choice;
  const t = copy[lang];
  const [catalog, setCatalog] = useState<Catalog | null>(null),
    [account, setAccount] = useState<Account | null>(null);
  const [overlay, setOverlay] = useState<Overlay>(null),
    [mobile, setMobile] = useState(false),
    [clientTab, setClientTab] = useState(2),
    [glassTab, setGlassTab] = useState(1),
    [tier, setTier] = useState<"7d" | "30d" | "lifetime">("30d"),
    [licenseKey, setLicenseKey] = useState<string | null>(null),
    [licenseCopied, setLicenseCopied] = useState(false),
    [sky, setSky] = useState(0),
    [faq, setFaq] = useState<number | null>(0);
  const [busy, setBusy] = useState(""),
    [loadError, setLoadError] = useState(false),
    [notice, setNotice] = useState<{
      key?: keyof typeof t;
      code?: string;
    } | null>(null);
  const closeRef = useRef<HTMLButtonElement>(null);
  const [now, setNow] = useState(Date.now());
  useEffect(() => {
    const timer = setInterval(() => setNow(Date.now()), 30_000);
    return () => clearInterval(timer);
  }, []);
  useEffect(() => {
    document.documentElement.lang = lang;
    document.title = t.title;
    document
      .querySelector('meta[name="description"]')
      ?.setAttribute("content", t.heroText);
  }, [lang, t]);
  useEffect(() => {
    const update = () => setBrowserLanguage(detectLanguage());
    window.addEventListener("languagechange", update);
    return () => window.removeEventListener("languagechange", update);
  }, []);
  useEffect(() => {
    try {
      localStorage.setItem("blacklist-language", choice);
    } catch {
      /* storage unavailable */
    }
  }, [choice]);
  async function reload() {
    try {
      const [site, me] = await Promise.all([
        api<Catalog>("/api/catalog"),
        api<{ user: Account | null }>("/api/me"),
      ]);
      setCatalog(site);
      setAccount(me.user);
      setLoadError(false);
    } catch {
      setLoadError(true);
    }
  }
  useEffect(() => {
    const txn = new URLSearchParams(location.search).get("license_txn");
    if (!txn) return;
    history.replaceState(null, "", location.pathname + location.hash);
    void (async () => {
      try {
        const r = await api<{ key?: string }>(
          `/api/license/delivery?txn=${encodeURIComponent(txn)}`,
        );
        if (r.key) {
          setLicenseKey(r.key);
          setLicenseCopied(false);
          setOverlay("license");
        }
      } catch {
        // Bilinmeyen veya coktan teslim edilmis islem: sessizce gec.
      }
    })();
  }, []);
  useEffect(() => {
    void reload();
    if (new URLSearchParams(location.search).has("panel")) {
      setOverlay("account");
      history.replaceState({}, "", "/");
    }
  }, []);
  useEffect(() => {
    if (!notice) return;
    const timer = setTimeout(() => setNotice(null), 7000);
    return () => clearTimeout(timer);
  }, [notice]);
  const fail = (error: unknown) =>
    setNotice({
      code: error instanceof ApiFailure ? error.code : "service_unavailable",
    });
  function localizedError(code?: string) {
    return code
      ? (t.errors as Record<string, string>)[code] || t.genericError
      : t.genericError;
  }
  useEffect(() => {
    if (!overlay) return;
    const previous = document.activeElement as HTMLElement | null;
    const before = document.body.style.overflow;
    document.body.style.overflow = "hidden";
    closeRef.current?.focus();
    const key = (event: KeyboardEvent) => {
      if (event.key === "Escape") setOverlay(null);
      if (event.key === "Tab") {
        const nodes = Array.from(
          document.querySelectorAll<HTMLElement>(
            '[role="dialog"] button, [role="dialog"] a[href], [role="dialog"] summary',
          ),
        ).filter((x) => !x.hasAttribute("disabled"));
        const first = nodes[0],
          last = nodes.at(-1);
        if (!first || !last) return;
        if (event.shiftKey && document.activeElement === first) {
          event.preventDefault();
          last.focus();
        } else if (!event.shiftKey && document.activeElement === last) {
          event.preventDefault();
          first.focus();
        }
      }
    };
    window.addEventListener("keydown", key);
    return () => {
      document.body.style.overflow = before;
      window.removeEventListener("keydown", key);
      previous?.focus();
    };
  }, [overlay]);
  function openAccount() {
    setOverlay("account");
    setMobile(false);
  }
  function community() {
    if (catalog?.inviteUrl)
      window.open(catalog.inviteUrl, "_blank", "noopener,noreferrer");
    else setNotice({ key: "noInvite" });
  }
  async function login() {
    setBusy("login");
    try {
      const site = await api<Catalog>("/api/catalog");
      if (!site.discordConfigured) {
        setNotice({ key: "noDiscord" });
        return;
      }
      location.assign("/api/auth/discord");
    } catch (error) {
      fail(error);
    } finally {
      setBusy("");
    }
  }
  async function checkout() {
    setBusy("checkout");
    try {
      const r = await api<{ checkoutUrl: string }>("/api/checkout", "POST", {
        tier,
      });
      location.assign(r.checkoutUrl);
    } catch (error) {
      fail(error);
    } finally {
      setBusy("");
    }
  }
  async function refresh() {
    setBusy("refresh");
    try {
      await api("/api/membership/refresh", "POST");
      await reload();
      setNotice({ key: "refreshed" });
    } catch (error) {
      fail(error);
    } finally {
      setBusy("");
    }
  }
  async function logout() {
    setBusy("logout");
    try {
      await api("/api/logout", "POST");
      setAccount(null);
    } catch (error) {
      fail(error);
    } finally {
      setBusy("");
    }
  }
  async function download(channel: "free" | "plus") {
    if (!account) {
      openAccount();
      return;
    }
    setBusy(channel);
    try {
      const result = await api<{ url: string }>(
        "/api/downloads/authorize",
        "POST",
        { channel },
      );
      const response = await fetch(result.url, { credentials: "same-origin" });
      if (!response.ok) {
        const value = (await response.json().catch(() => null)) as {
          error?: string;
        } | null;
        throw new ApiFailure(value?.error || "service_unavailable");
      }
      const blob = await response.blob(),
        url = URL.createObjectURL(blob);
      const header = response.headers.get("Content-Disposition") || "";
      const name =
        /filename="([a-zA-Z0-9._-]+\.jar)"/.exec(header)?.[1] ||
        `BlackList-${channel}.jar`;
      const link = document.createElement("a");
      link.href = url;
      link.download = name;
      link.click();
      setTimeout(() => URL.revokeObjectURL(url), 60_000);
      setNotice({ key: "downloadStarted" });
    } catch (error) {
      fail(error);
      await reload();
    } finally {
      setBusy("");
    }
  }
  const clientFiles = ["home", "workspace", "modules", "cosmetics"];
  const blocked = !!account && account.cooldownUntil > now;
  const dateFormat = new Intl.DateTimeFormat(
    lang === "tr" ? "tr-TR" : "en-GB",
    { dateStyle: "medium", timeStyle: "short" },
  );
  const gallery = (image: string, title: string) =>
    setOverlay({ image: `/client/${image}.webp`, title });
  const dialogTitle =
    typeof overlay === "object" && overlay
      ? overlay.title
      : overlay === "account"
        ? t.panelTitle
        : overlay === "license"
          ? t.licenseTitle
          : overlay === "vip"
            ? t.vipTitle
          : overlay === "privacy"
            ? t.privacy
            : t.terms;
  return (
    <>
      <a className="skip-link" href="#main">
        {t.skip}
      </a>
      <header className="site-header">
        <div className="wrap nav">
          <Logo />
          <nav
            className={mobile ? "nav-links is-open" : "nav-links"}
            aria-label={t.menu}
          >
            {t.nav.map((label, i) => (
              <a
                key={i}
                href={["#client", "#glass", "#skies", "#editions"][i]}
                onClick={() => setMobile(false)}
              >
                {label}
              </a>
            ))}
          </nav>
          <div className="nav-actions">
            <label className="language-control">
              <span className="sr-only">Language / Dil</span>
              <select
                aria-label="Language / Dil"
                value={choice}
                onChange={(e) => setChoice(e.target.value as LanguageChoice)}
              >
                <option value="auto">Auto · {lang.toUpperCase()}</option>
                <option value="tr">Türkçe</option>
                <option value="en">English</option>
              </select>
            </label>
            <button className="account-button" onClick={openAccount}>
              {account ? account.username : t.account}
              <ArrowUpRight size={14} />
            </button>
            <button
              className="icon-button mobile-menu"
              aria-label={t.menu}
              aria-expanded={mobile}
              onClick={() => setMobile(!mobile)}
            >
              {mobile ? <X size={20} /> : <Menu size={20} />}
            </button>
          </div>
        </div>
      </header>
      <main id="main">
        <section className="hero">
          <div className="hero-nebula" />
          <div className="hero-stars" />
          <div className="wrap hero-content">
            <div className="hero-eyebrow">
              <span className="status-dot" />
              {t.heroTag}
              <span className="hero-beta">BETA</span>
            </div>
            <h1>
              {t.heroFirst}
              <br />
              <span>{t.heroSecond}</span>
            </h1>
            <p className="hero-description">{t.heroText}</p>
            <div className="hero-buttons">
              <button className="button primary" onClick={openAccount}>
                <Download size={17} />
                {t.download}
                <ArrowUpRight size={16} />
              </button>
              <a className="button secondary" href="#client">
                {t.explore}
                <ArrowDown size={15} />
              </a>
            </div>
            <p className="hero-compat">{t.heroNote}</p>
            <div className="hero-product">
              <div className="product-window">
                <div className="window-bar">
                  <div className="window-dots">
                    <i />
                    <i />
                    <i />
                  </div>
                  <span>{t.heroFrame}</span>
                  <span className="window-live">
                    {t.status}
                    <span className="status-dot" />
                  </span>
                </div>
                <button
                  className="hero-image-button"
                  onClick={() => gallery("home", t.clientTabs[0])}
                  aria-label={t.openImage}
                >
                  <img
                    src="/client/home.webp"
                    alt={`${t.capture} — BlackList main menu`}
                    width="1568"
                    height="884"
                    fetchPriority="high"
                  />
                  <span className="image-expand">
                    <Expand size={16} />
                  </span>
                </button>
              </div>
              <div className="loader-ticket">
                <img src="/brand/blacklist.png" alt="" />
                <div>
                  <b>VIP LOADER</b>
                  <span>FREE / VIP</span>
                </div>
                <button
                  className="icon-button"
                  aria-label={t.download}
                  onClick={openAccount}
                >
                  <ArrowUpRight size={20} />
                </button>
              </div>
            </div>
            <div className="hero-image-caption">
              <span>
                <span className="status-dot" />
                {t.capture}
              </span>
              <span>01 / BLACKLIST</span>
            </div>
          </div>
        </section>
        <div className="wrap highlights">
          <a href="#editions">
            <span className="highlight-index">01</span>
            <div>
              <h2>{t.miniFree}</h2>
              <p>{t.miniFreeText}</p>
            </div>
            <ArrowUpRight size={17} />
          </a>
          <a href="#glass">
            <span className="highlight-index">02</span>
            <div>
              <h2>{t.miniGlass}</h2>
              <p>{t.miniGlassText}</p>
            </div>
            <ArrowUpRight size={17} />
          </a>
          <a href="#skies">
            <span className="highlight-index">03</span>
            <div>
              <h2>{t.miniSkies}</h2>
              <p>{t.miniSkiesText}</p>
            </div>
            <ArrowUpRight size={17} />
          </a>
        </div>
        <section className="section wrap film-section" id="loader-film">
          <p className="eyebrow">{t.filmKicker}</p>
          <h2>
            {t.filmTitle}
          </h2>
          <p className="film-text">{t.filmText}</p>
          <PromoFilm labels={t} />
        </section>
        <section className="section wrap features-section" id="features">
          <div className="section-heading">
            <div>
              <p className="eyebrow">{t.featuresKicker}</p>
              <h2>{t.featuresTitle}</h2>
            </div>
            <p className="section-description">{t.featuresText}</p>
          </div>
          <div className="features-grid">
            {t.features.map((f, i) => {
              const Icon = FEATURE_ICONS[i] ?? Sparkles;
              return (
                <article className="feature-card" key={f.title}>
                  <span className="feature-icon">
                    <Icon size={22} aria-hidden />
                  </span>
                  <h3>{f.title}</h3>
                  <p>{f.text}</p>
                </article>
              );
            })}
          </div>
          <div className="stats-row">
            {t.stats.map((st) => (
              <div className="stat-item" key={st.label}>
                <strong>{st.value}</strong>
                <span>{st.label}</span>
              </div>
            ))}
          </div>
        </section>
        <section className="section wrap" id="client">
          <div className="section-heading">
            <div>
              <p className="eyebrow">{t.clientKicker}</p>
              <h2>
                {t.clientTitle}
                <br />
                <span>{t.clientTitleAccent}</span>
              </h2>
            </div>
            <p className="section-description">{t.clientText}</p>
          </div>
          <div className="client-tabs" role="tablist" aria-label="Client">
            {t.clientTabs.map((label, i) => (
              <button
                key={i}
                id={`client-tab-${i}`}
                role="tab"
                aria-selected={clientTab === i}
                aria-controls="client-scene"
                onClick={() => setClientTab(i)}
              >
                <span>0{i + 1}</span>
                {label}
                <ArrowUpRight size={14} />
              </button>
            ))}
          </div>
          <div
            id="client-scene"
            className="client-scene"
            role="tabpanel"
            aria-labelledby={`client-tab-${clientTab}`}
          >
            <button
              className="screenshot-button"
              onClick={() =>
                gallery(clientFiles[clientTab], t.clientTabs[clientTab])
              }
              aria-label={t.openImage}
            >
              <img
                src={`/client/${clientFiles[clientTab]}.webp`}
                alt={`${t.capture} — ${t.clientTabs[clientTab]}`}
                loading="lazy"
                width="1568"
                height="884"
              />
              <span className="image-expand">
                <Expand size={18} />
              </span>
            </button>
            <div className="scene-caption">
              <span>{t.capture}</span>
              <span>{t.clientTabs[clientTab]}</span>
            </div>
          </div>
        </section>
        <section className="glass-section" id="glass">
          <div className="wrap glass-layout">
            <div className="glass-copy">
              <p className="eyebrow">{t.glassKicker}</p>
              <h2>
                {t.glassTitle}
                <br />
                <span>{t.glassAccent}</span>
              </h2>
              <p className="section-description">{t.glassText}</p>
              <div className="glass-tabs" role="tablist" aria-label="Glass">
                {t.glassTabs.map((label, i) => (
                  <button
                    id={`glass-tab-${i}`}
                    aria-controls="glass-scene"
                    role="tab"
                    aria-selected={glassTab === i}
                    key={i}
                    onClick={() => setGlassTab(i)}
                  >
                    {label}
                    <span>{i === 0 ? "01" : "02"}</span>
                  </button>
                ))}
              </div>
              <ul className="glass-facts">
                {t.glassFacts.map((text) => (
                  <li key={text}>
                    <span className="small-check">
                      <Check size={12} />
                    </span>
                    {text}
                  </li>
                ))}
              </ul>
            </div>
            <div
              className="glass-media"
              id="glass-scene"
              role="tabpanel"
              aria-labelledby={`glass-tab-${glassTab}`}
            >
              <div className="media-frame">
                <div className="media-top">
                  <span className="status-dot" />
                  GLASS / {glassTab === 0 ? "HANDS" : "BODY"}
                  <span>{t.web3d}</span>
                </div>
                <Suspense
                  fallback={<div className="viewer-loading">{t.loading3d}</div>}
                >
                  <GlassPreview
                    mode={glassTab === 0 ? "hands" : "body"}
                    label={t.glass3dLabel}
                    labels={t.viewer}
                  />
                </Suspense>
                <div className="media-bottom">
                  <span>{t.glassWebNote}</span>
                  <span>1.21.11</span>
                </div>
              </div>
              <p className="media-footnote">{t.glassProof}</p>
            </div>
          </div>
        </section>
        <section className="section wrap skies-section" id="skies">
          <div className="section-heading">
            <div>
              <p className="eyebrow">{t.skyKicker}</p>
              <h2>
                {t.skyTitle}
                <br />
                <span>{t.skyAccent}</span>
              </h2>
            </div>
            <p className="section-description">{t.skyText}</p>
          </div>
          <div className="sky-showcase">
            <div className="sky-main">
              <div className="sky-title">
                <div>
                  <span>
                    {t.skyMode} / {skyScenes[sky].number}
                  </span>
                  <h3>{skyScenes[sky].name}</h3>
                </div>
                <div className="sky-arrows">
                  <button
                    className="icon-button"
                    aria-label={t.scenePrev}
                    onClick={() => setSky((sky + 6) % 7)}
                  >
                    <ChevronLeft size={18} />
                  </button>
                  <button
                    className="icon-button"
                    aria-label={t.sceneNext}
                    onClick={() => setSky((sky + 1) % 7)}
                  >
                    <ChevronRight size={18} />
                  </button>
                </div>
              </div>
              <SkyPreview
                sky={sky}
                label={`${skyScenes[sky].name} — ${t.shaderCaption}`}
                labels={t.viewer}
              />
              <div className="sky-caption">
                <span className="status-dot" />
                {t.shaderCaption}
                <span>360° / WEBGL 2</span>
              </div>
            </div>
            <div
              className="sky-options"
              role="tablist"
              aria-label="Shader Skies"
            >
              {skyScenes.map((scene, i) => (
                <button
                  key={scene.name}
                  role="tab"
                  aria-selected={sky === i}
                  onClick={() => setSky(i)}
                >
                  <span className="sky-thumb">
                    <img
                      src={`/client/shader-${scene.file}.webp`}
                      alt=""
                      loading="lazy"
                    />
                  </span>
                  <span>
                    <small>{scene.number}</small>
                    {scene.name}
                  </span>
                  {sky === i ? (
                    <span className="sky-selected">
                      <Check size={12} />
                    </span>
                  ) : (
                    <ArrowUpRight size={13} />
                  )}
                </button>
              ))}
            </div>
          </div>
          <p className="media-footnote">{t.skyFootnote}</p>
        </section>
        <section className="editions-section" id="editions">
          <div className="wrap">
            <div className="section-heading">
              <div>
                <p className="eyebrow">{t.plansKicker}</p>
                <h2>
                  {t.plansTitle}
                  <br />
                  <span>{t.plansAccent}</span>
                </h2>
              </div>
              <p className="section-description">{t.plansText}</p>
            </div>
            <div className="plan-grid">
              <article className="plan-card">
                <div className="plan-brand">
                  <img src="/brand/blacklist.png" alt="" />
                  <span>BLACKLIST / FREE</span>
                  <span className="plan-tag">FREE</span>
                </div>
                <h3>Free</h3>
                <p>{t.freeSub}</p>
                <div className="plan-price">
                  {t.freePrice}
                  <span>{t.freePriceNote}</span>
                </div>
                <button
                  className="button secondary"
                  onClick={() => void download("free")}
                >
                  {t.freeButton}
                  <ArrowUpRight size={17} />
                </button>
                <ul>
                  {t.freeList.map((item) => (
                    <li key={item}>
                      <Check size={14} />
                      {item}
                    </li>
                  ))}
                </ul>
                <div className="plan-status">
                  <span className="status-dot" />
                  {catalog?.releases.some((r) => r.channel === "free")
                    ? t.releaseReady
                    : t.noRelease}
                </div>
              </article>
              <article className="plan-card vip-card">
                <div className="plan-brand">
                  <img src="/brand/blacklist.png" alt="" />
                  <span>BLACKLIST / VIP</span>
                  <span className="plan-tag">VIP</span>
                </div>
                <h3>
                  VIP <span>Loader</span>
                </h3>
                <p>{t.vipSub}</p>
                <div
                  className="tier-picker"
                  role="radiogroup"
                  aria-label={t.vipPriceNote}
                >
                  {(
                    [
                      ["7d", t.tier7d, t.price7d],
                      ["30d", t.tier30d, t.price30d],
                      ["lifetime", t.tierLifetime, t.priceLifetime],
                    ] as const
                  ).map(([id, label, price]) => {
                    const enabled =
                      !catalog?.tiers ||
                      catalog.tiers.some((x) => x.id === id && x.enabled);
                    return (
                      <button
                        key={id}
                        type="button"
                        role="radio"
                        aria-checked={tier === id}
                        disabled={!enabled}
                        className={`tier-chip${tier === id ? " selected" : ""}`}
                        onClick={() => setTier(id)}
                      >
                        <span>{label}</span>
                        <strong>{price}</strong>
                      </button>
                    );
                  })}
                </div>
                <div className="plan-price">
                  {
                    {
                      "7d": t.price7d,
                      "30d": t.price30d,
                      lifetime: t.priceLifetime,
                    }[tier]
                  }
                  <span>{t.vipPriceNote}</span>
                </div>
                <button
                  className="button primary"
                  onClick={() =>
                    catalog?.checkoutEnabled
                      ? void (account ? checkout() : login())
                      : setOverlay("vip")
                  }
                >
                  {catalog?.checkoutEnabled ? t.checkoutNow : t.vipButton}
                  <ArrowUpRight size={17} />
                </button>
                <ul>
                  {t.vipList.map((item) => (
                    <li key={item}>
                      <Check size={14} />
                      {item}
                    </li>
                  ))}
                </ul>
                <div className="plan-status">
                  <span className="status-dot" />
                  {catalog?.releases.some((r) => r.channel === "plus")
                    ? t.releaseReady
                    : t.noRelease}
                </div>
              </article>
            </div>
            <p className="plan-disclaimer">{t.planDisclaimer}</p>
            <div className="membership-rule">
              <span className="rule-number">
                07<span>{t.days}</span>
              </span>
              <div>
                <h3>{t.ruleTitle}</h3>
                <p>{t.ruleText}</p>
              </div>
            </div>
          </div>
        </section>
        <section className="section wrap faq-section" id="faq">
          <div className="faq-heading">
            <p className="eyebrow">{t.faqKicker}</p>
            <h2>{t.faqTitle}</h2>
            <button className="text-button" onClick={community}>
              {t.join}
              <ArrowUpRight size={15} />
            </button>
          </div>
          <div className="faq-list">
            {t.faqs.map(([question, answer], i) => (
              <article className="faq-item" key={i}>
                <h3>
                  <button
                    aria-expanded={faq === i}
                    aria-controls={`answer-${i}`}
                    onClick={() => setFaq(faq === i ? null : i)}
                  >
                    <span>0{i + 1}</span>
                    {question}
                    <span className="faq-sign">{faq === i ? "−" : "+"}</span>
                  </button>
                </h3>
                <div id={`answer-${i}`} hidden={faq !== i}>
                  <p>{answer}</p>
                </div>
              </article>
            ))}
          </div>
        </section>
        <section className="wrap community-section">
          <div className="community-panel">
            <img
              className="community-watermark"
              src="/brand/blacklist.png"
              alt=""
            />
            <div>
              <p className="eyebrow">{t.communityKicker}</p>
              <h2>{t.communityTitle}</h2>
              <p>{t.communityText}</p>
            </div>
            <button className="button primary" onClick={community}>
              {t.join}
              <ArrowUpRight size={17} />
            </button>
          </div>
        </section>
      </main>
      <footer className="wrap footer">
        <div className="footer-top">
          <Logo footer />
          <span>{t.tagline}</span>
          <div>
            <button onClick={() => setOverlay("privacy")}>{t.privacy}</button>
            <button onClick={() => setOverlay("terms")}>{t.terms}</button>
            <button onClick={community}>
              Discord
              <ArrowUpRight size={12} />
            </button>
          </div>
        </div>
        <div className="footer-bottom">
          <span>© {new Date().getFullYear()} BLACKLIST</span>
          <span>{t.footerNote}</span>
          <span>
            <span className="status-dot" />
            {t.preview}
          </span>
        </div>
      </footer>
      {notice && (
        <div className="toast" role="status">
          <AlertCircle size={18} />
          <p>
            {notice.code ? localizedError(notice.code) : String(t[notice.key!])}
          </p>
          <button
            className="icon-button"
            aria-label={t.close}
            onClick={() => setNotice(null)}
          >
            <X size={17} />
          </button>
        </div>
      )}
      {overlay && (
        <div
          className={`modal-backdrop ${typeof overlay === "object" ? "gallery-backdrop" : ""}`}
          onClick={() => setOverlay(null)}
        >
          <section
            className={`modal ${typeof overlay === "object" ? "gallery-modal" : ""}`}
            role="dialog"
            aria-modal="true"
            aria-labelledby="dialog-title"
            onClick={(e) => e.stopPropagation()}
          >
            <button
              ref={closeRef}
              className="icon-button modal-close"
              aria-label={t.close}
              onClick={() => setOverlay(null)}
            >
              <X size={20} />
            </button>
            {typeof overlay === "object" ? (
              <>
                <h2 id="dialog-title">{overlay.title}</h2>
                <img
                  className="full-capture"
                  src={overlay.image}
                  alt={`${t.capture} — ${overlay.title}`}
                />
                <p className="gallery-note">{t.captureNote}</p>
              </>
            ) : (
              <>
                <img
                  className="modal-logo"
                  src="/brand/blacklist.png"
                  alt="BlackList"
                />
                <p className="eyebrow">BLACKLIST / VIP LOADER</p>
                <h2 id="dialog-title">{dialogTitle}</h2>
                {overlay === "account" ? (
                  <>
                    <p className="modal-description">{t.panelDescription}</p>
                    {loadError && (
                      <div className="notice warning">
                        <p>{t.unavailable}</p>
                        <button onClick={() => void reload()}>{t.retry}</button>
                      </div>
                    )}
                    <div className="account-profile">
                      <div className="account-avatar">
                        {account?.avatar ? (
                          <img src={account.avatar} alt="" />
                        ) : (
                          <img src="/brand/blacklist.png" alt="" />
                        )}
                      </div>
                      <div>
                        <b>{account ? account.username : t.notConnected}</b>
                        <span>
                          {account
                            ? `${account.plan === "plus" ? "VIP" : "Free"} · ${account.membership === "member" ? t.member : account.membership === "absent" ? t.absent : t.unknown}`
                            : t.identityNote}
                        </span>
                      </div>
                      {account && (
                        <button
                          className="icon-button"
                          disabled={!!busy}
                          aria-label={t.logout}
                          onClick={() => void logout()}
                        >
                          <LogOut size={18} />
                        </button>
                      )}
                    </div>
                    {account ? (
                      <button
                        className="text-button refresh-button"
                        disabled={!!busy}
                        onClick={() => void refresh()}
                      >
                        <RefreshCw
                          className={busy === "refresh" ? "spin" : ""}
                          size={14}
                        />
                        {t.refresh}
                      </button>
                    ) : (
                      <button
                        className="button primary connect-button"
                        onClick={() => void login()}
                        disabled={!!busy}
                      >
                        {busy === "login" && (
                          <LoaderCircle size={17} className="spin" />
                        )}
                        {t.continueDiscord}
                        <ArrowUpRight size={16} />
                      </button>
                    )}
                    {blocked && (
                      <div className="notice warning">
                        <p>
                          <b>{t.cooldownTitle}</b>
                          <br />
                          {t.cooldownEnd}:{" "}
                          {dateFormat.format(account.cooldownUntil)}
                        </p>
                      </div>
                    )}
                    <div className="download-list">
                      {(["free", "plus"] as const).map((channel) => {
                        const release = catalog?.releases.find(
                          (r) => r.channel === channel,
                        );
                        return (
                          <div className="download-row" key={channel}>
                            <img src="/brand/blacklist.png" alt="" />
                            <div>
                              <b>
                                BlackList {channel === "free" ? "Free" : "VIP"}
                              </b>
                              <span>
                                {release
                                  ? `${release.version} · ${(release.size / 1048576).toFixed(1)} MB`
                                  : t.noRelease}
                              </span>
                              {release && (
                                <details>
                                  <summary>{t.checksum}</summary>
                                  <code>{release.sha256}</code>
                                </details>
                              )}
                            </div>
                            <button
                              className="icon-button"
                              disabled={!!busy || blocked}
                              aria-label={`${t.downloadFile} ${channel === "free" ? "Free" : "VIP"}`}
                              onClick={() => void download(channel)}
                            >
                              {busy === channel ? (
                                <LoaderCircle className="spin" size={18} />
                              ) : (
                                <Download size={18} />
                              )}
                            </button>
                          </div>
                        );
                      })}
                    </div>
                    <div className="notice">
                      <p>{t.panelWarning}</p>
                    </div>
                  </>
                ) : overlay === "license" ? (
                  <>
                    <p className="modal-description">{t.licenseNote}</p>
                    <p className="license-key-box">{licenseKey}</p>
                    <button
                      className="button primary connect-button"
                      onClick={async () => {
                        if (!licenseKey) return;
                        try {
                          await navigator.clipboard.writeText(licenseKey);
                          setLicenseCopied(true);
                        } catch {
                          // Pano erisimi yoksa anahtar ekranda gorunur kalir.
                        }
                      }}
                    >
                      {licenseCopied ? t.keyCopied : t.copyKey}
                      <ArrowUpRight size={17} />
                    </button>
                  </>
                ) : overlay === "vip" ? (
                  <>
                    <p className="modal-description">{t.vipDescription}</p>
                    {account?.plan === "plus" ? (
                      <p className="modal-description">{t.vipActive}</p>
                    ) : catalog?.checkoutEnabled ? (
                      <>
                        <button
                          className="button primary connect-button"
                          disabled={busy === "checkout"}
                          onClick={() =>
                            void (account ? checkout() : login())
                          }
                        >
                          {t.checkoutNow}
                          <ArrowUpRight size={17} />
                        </button>
                        <button className="button connect-button" onClick={community}>
                          {t.join}
                        </button>
                      </>
                    ) : (
                      <button
                        className="button primary connect-button"
                        onClick={community}
                      >
                        {t.join}
                        <ArrowUpRight size={17} />
                      </button>
                    )}
                  </>
                ) : (
                  <>
                    <p className="legal-draft">{t.draft}</p>
                    <div className="legal-content">
                      {(overlay === "privacy"
                        ? t.privacyText
                        : t.termsText
                      ).map((text) => (
                        <p key={text}>{text}</p>
                      ))}
                    </div>
                  </>
                )}
              </>
            )}
          </section>
        </div>
      )}
    </>
  );
}
createRoot(document.getElementById("root")!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
