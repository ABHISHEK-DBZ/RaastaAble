(() => {
  const prefersReduced = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const finePointer = window.matchMedia("(hover: hover) and (pointer: fine)").matches;

  // 1. Navbar & Mobile Drawer
  const navbar = document.getElementById("navbar");
  const mobileBtn = document.getElementById("mobileMenuBtn");
  const mobileDrawer = document.getElementById("mobileDrawer");
  if (mobileBtn && mobileDrawer) {
    mobileBtn.addEventListener("click", () => {
      const open = mobileDrawer.classList.toggle("is-open");
      mobileBtn.setAttribute("aria-expanded", String(open));
    });
    mobileDrawer.querySelectorAll("a").forEach((a) => {
      a.addEventListener("click", () => {
        mobileDrawer.classList.remove("is-open");
        mobileBtn.setAttribute("aria-expanded", "false");
      });
    });
  }

  // 2. Typewriter Subtitle
  const typeEl = document.getElementById("heroTypewriter");
  if (typeEl && !prefersReduced) {
    const phrases = (typeEl.getAttribute("data-phrases") || "").split("|").filter(Boolean);
    let pIdx = 0;
    let cIdx = phrases[0] ? phrases[0].length : 0;
    let deleting = true;
    window.setInterval(() => {
      if (phrases.length === 0) return;
      const cur = phrases[pIdx];
      if (deleting) {
        cIdx = Math.max(0, cIdx - 1);
        typeEl.textContent = cur.slice(0, cIdx) || "\u00A0";
        if (cIdx === 0) {
          deleting = false;
          pIdx = (pIdx + 1) % phrases.length;
        }
      } else {
        cIdx = Math.min(cur.length, cIdx + 1);
        typeEl.textContent = cur.slice(0, cIdx);
        if (cIdx === cur.length) deleting = true;
      }
    }, 68);
  }

  // 3. Physics Particle Network Canvas
  const canvas = document.getElementById("particleCanvas");
  if (canvas && !prefersReduced) {
    const ctx = canvas.getContext("2d");
    let width = 0, height = 0;
    let pointerX = -9999, pointerY = -9999;
    const nodes = [];

    function resizeCanvas() {
      const rect = canvas.getBoundingClientRect();
      width = rect.width;
      height = rect.height;
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      canvas.width = Math.floor(width * dpr);
      canvas.height = Math.floor(height * dpr);
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      if (nodes.length === 0) {
        const count = width < 640 ? 16 : 32;
        for (let i = 0; i < count; i++) {
          const hx = ((i * 73) % 100) / 100 * width;
          const hy = ((i * 41) % 100) / 100 * height;
          nodes.push({ x: hx, y: hy, hx, hy, vx: 0, vy: 0 });
        }
      }
    }
    resizeCanvas();
    window.addEventListener("resize", resizeCanvas);

    if (finePointer) {
      window.addEventListener("pointermove", (e) => {
        const r = canvas.getBoundingClientRect();
        pointerX = e.clientX - r.left;
        pointerY = e.clientY - r.top;
      });
    }

    function stepParticles() {
      ctx.clearRect(0, 0, width, height);
      for (let i = 0; i < nodes.length; i++) {
        const n = nodes[i];
        n.vx += (n.hx - n.x) * 0.015;
        n.vy += (n.hy - n.y) * 0.015;
        const dx = n.x - pointerX;
        const dy = n.y - pointerY;
        const distSq = dx * dx + dy * dy;
        if (distSq > 1 && distSq < 22500) {
          const f = 170 / distSq;
          n.vx += dx * f;
          n.vy += dy * f;
        }
        n.vx *= 0.88;
        n.vy *= 0.88;
        n.x += n.vx;
        n.y += n.vy;

        ctx.fillStyle = "rgba(0, 107, 102, 0.22)";
        ctx.beginPath();
        ctx.arc(n.x, n.y, 3, 0, Math.PI * 2);
        ctx.fill();

        for (let j = i + 1; j < nodes.length; j++) {
          const m = nodes[j];
          const lx = n.x - m.x;
          const ly = n.y - m.y;
          if (lx * lx + ly * ly < 19600) {
            ctx.strokeStyle = "rgba(0, 107, 102, 0.10)";
            ctx.lineWidth = 1;
            ctx.beginPath();
            ctx.moveTo(n.x, n.y);
            ctx.lineTo(m.x, m.y);
            ctx.stroke();
          }
        }
      }
      requestAnimationFrame(stepParticles);
    }
    requestAnimationFrame(stepParticles);
  }

  // 4. Interactive Hero Phone Tiles
  const heroTiles = Array.from(document.querySelectorAll("#heroPhone .tile"));
  const heroPreviewBadge = document.getElementById("heroPreviewBadge");
  const heroPreviewTitle = document.getElementById("heroPreviewTitle");
  const heroPreviewMeta = document.getElementById("heroPreviewMeta");
  heroTiles.forEach((tile) => {
    tile.addEventListener("click", () => {
      heroTiles.forEach((t) => t.classList.remove("is-selected"));
      tile.classList.add("is-selected");
      if (heroPreviewBadge) heroPreviewBadge.textContent = tile.getAttribute("data-badge") || "";
      if (heroPreviewTitle) heroPreviewTitle.textContent = tile.getAttribute("data-title") || "";
      if (heroPreviewMeta) heroPreviewMeta.textContent = tile.getAttribute("data-meta") || "";
    });
  });

  // 5. Damped Spring Physics for Hero 3D Phone
  const heroStage = document.getElementById("heroStage");
  const heroPhone = document.getElementById("heroPhone");
  const floatLeft = document.getElementById("floatLeft");
  const floatRight = document.getElementById("floatRight");
  let targetRx = 4, targetRy = -8, curRx = 4, curRy = -8, velRx = 0, velRy = 0;

  if (heroStage && heroPhone && finePointer && !prefersReduced) {
    heroStage.addEventListener("pointermove", (e) => {
      if (e.target && e.target.closest(".tile")) {
        targetRx = 0;
        targetRy = 0;
        return;
      }
      const rect = heroStage.getBoundingClientRect();
      const nx = (e.clientX - rect.left) / rect.width - 0.5;
      const ny = (e.clientY - rect.top) / rect.height - 0.5;
      targetRy = -8 + nx * 18;
      targetRx = 4 - ny * 12;
      if (floatLeft) floatLeft.style.transform = `translate3d(${(nx * -14).toFixed(1)}px, ${(ny * -10).toFixed(1)}px, 0)`;
      if (floatRight) floatRight.style.transform = `translate3d(${(nx * 14).toFixed(1)}px, ${(ny * 10).toFixed(1)}px, 0)`;
    });
    heroStage.addEventListener("pointerleave", () => {
      targetRx = 4;
      targetRy = -8;
      if (floatLeft) floatLeft.style.transform = "";
      if (floatRight) floatRight.style.transform = "";
    });

    function stepHeroSpring() {
      velRx = (velRx + (targetRx - curRx) * 0.10) * 0.78;
      velRy = (velRy + (targetRy - curRy) * 0.10) * 0.78;
      curRx += velRx;
      curRy += velRy;
      heroPhone.style.transform = `rotateY(${curRy.toFixed(2)}deg) rotateX(${curRx.toFixed(2)}deg)`;
      requestAnimationFrame(stepHeroSpring);
    }
    requestAnimationFrame(stepHeroSpring);
  }

  // 6. Scroll Reveals + Scroll Color Narrative + 3D Tour
  const revealEls = document.querySelectorAll("[data-reveal]");
  if (prefersReduced) {
    revealEls.forEach((el) => el.classList.add("is-visible"));
  } else {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            observer.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.12 }
    );
    revealEls.forEach((el) => observer.observe(el));
  }

  const narrativeEl = document.getElementById("scrollColorText");
  let wordSpans = [];
  if (narrativeEl) {
    const words = narrativeEl.textContent.trim().split(/\s+/);
    const accentWords = new Set(["RaastaAble", "Unknown", "kerbs", "stairs"]);
    narrativeEl.innerHTML = words
      .map((w) => {
        const clean = w.replace(/[.,]/g, "");
        const cls = accentWords.has(clean) ? "scroll-word accent-target" : "scroll-word";
        return `<span class="${cls}">${w}</span>`;
      })
      .join(" ");
    wordSpans = Array.from(narrativeEl.querySelectorAll(".scroll-word"));
  }

  const scrollProgress = document.getElementById("scrollProgress");
  const filmFrame = document.querySelector("#film .film-frame");
  const tourSection = document.getElementById("tour");
  const tourPhone = document.getElementById("tourPhone");
  const tourSpineFill = document.getElementById("tourSpineFill");
  const tourSteps = Array.from(document.querySelectorAll(".tour-step"));
  const tourScreens = Array.from(document.querySelectorAll(".tour-screen"));
  const communityImg = document.querySelector(".community-photo img");

  function setActiveStep(stepIdx) {
    tourSteps.forEach((el, idx) => el.classList.toggle("is-active", idx === stepIdx));
    tourScreens.forEach((el, idx) => el.classList.toggle("is-active", idx === stepIdx));
    if (tourSection) tourSection.setAttribute("data-active-step", String(stepIdx));
    if (tourSpineFill) {
      const ratio = (stepIdx + 1) / Math.max(1, tourSteps.length);
      tourSpineFill.style.transform = `scaleY(${ratio.toFixed(2)})`;
    }
  }

  tourSteps.forEach((step, idx) => {
    step.addEventListener("click", () => setActiveStep(idx));
    step.addEventListener("mouseenter", () => setActiveStep(idx));
  });

  function updateOnScroll() {
    const scrollY = window.scrollY;
    if (navbar) navbar.classList.toggle("is-scrolled", scrollY > 24);
    const maxScroll = Math.max(1, document.documentElement.scrollHeight - window.innerHeight);
    if (scrollProgress) {
      scrollProgress.style.transform = `scaleX(${Math.min(1, scrollY / maxScroll).toFixed(4)})`;
    }
    if (prefersReduced) return;

    // Continuous Hero Scroll Parallax
    const heroProg = Math.min(1, scrollY / 520);
    if (floatLeft) floatLeft.style.transform = `translate3d(${(-heroProg * 18).toFixed(1)}px, ${(-heroProg * 24).toFixed(1)}px, 0)`;
    if (floatRight) floatRight.style.transform = `translate3d(${(heroProg * 18).toFixed(1)}px, ${(-heroProg * 24).toFixed(1)}px, 0)`;

    // Film Frame Smooth Scale-In on Scroll
    if (filmFrame) {
      const fRect = filmFrame.getBoundingClientRect();
      const vh = window.innerHeight || 800;
      const fProg = Math.max(0, Math.min(1, (vh - fRect.top) / (vh * 0.65)));
      const fScale = 0.94 + fProg * 0.06;
      filmFrame.style.transform = `scale(${fScale.toFixed(4)})`;
    }

    // Community Image Subtle Scroll Scrub
    if (communityImg) {
      const cRect = communityImg.getBoundingClientRect();
      const vh = window.innerHeight || 800;
      const cProg = Math.max(0, Math.min(1, (vh - cRect.top) / (vh * 0.9)));
      const cScale = 1.06 - cProg * 0.06;
      communityImg.style.transform = `scale(${cScale.toFixed(4)})`;
    }

    if (narrativeEl && wordSpans.length > 0) {
      const rect = narrativeEl.getBoundingClientRect();
      const vh = window.innerHeight || 800;
      const progress = Math.max(0, Math.min(1, (vh * 0.85 - rect.top) / (vh * 0.55)));
      const litCount = Math.floor(progress * wordSpans.length);
      wordSpans.forEach((span, idx) => {
        const lit = idx <= litCount;
        span.classList.toggle("is-lit", lit && !span.classList.contains("accent-target"));
        span.classList.toggle("is-accent", lit && span.classList.contains("accent-target"));
      });
    }

    if (tourPhone && tourSteps.length > 0 && tourSection) {
      const vh = window.innerHeight || 800;
      let activeIdx = 0;
      tourSteps.forEach((step, idx) => {
        const rect = step.getBoundingClientRect();
        if (rect.top <= vh * 0.52) activeIdx = idx;
      });
      setActiveStep(activeIdx);

      const sRect = tourSection.getBoundingClientRect();
      const sProg = Math.max(0, Math.min(1, -sRect.top / Math.max(1, sRect.height - vh)));
      const angleY = -10 + sProg * 20;
      const angleX = 5 - Math.sin(sProg * Math.PI) * 6;
      tourPhone.style.transform = `rotateY(${angleY.toFixed(2)}deg) rotateX(${angleX.toFixed(2)}deg)`;
    }
  }

  let ticking = false;
  window.addEventListener("scroll", () => {
    if (!ticking) {
      requestAnimationFrame(() => {
        updateOnScroll();
        ticking = false;
      });
      ticking = true;
    }
  }, { passive: true });
  updateOnScroll();

  // 7. Interactive Map Tabs
  const routeTabs = Array.from(document.querySelectorAll(".route-tab"));
  const mapRouteTitle = document.getElementById("mapRouteTitle");
  const mapRouteDesc = document.getElementById("mapRouteDesc");
  const mapActivePath = document.getElementById("mapActivePath");
  const routeConfigs = {
    accessible: {
      title: "Most Accessible Corridor",
      desc: "Prioritizes usable curb ramps, gentle slopes, and zero stairs.",
      d: "M80,245 L120,245 L120,150 L320,150 L320,55 L510,55",
      color: "#006B66"
    },
    shortest: {
      title: "Shortest Distance (Includes Barrier)",
      desc: "Minimizes distance along the southern lane, passing an amber barrier marker.",
      d: "M80,245 L320,245 L490,245 L490,55 L510,55",
      color: "#D99735"
    },
    alt: {
      title: "Alternative Corridor",
      desc: "Routes via the northern footpath where segments may need re-verification.",
      d: "M80,245 L120,245 L120,55 L510,55",
      color: "#4B5B67"
    }
  };
  routeTabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      routeTabs.forEach((t) => t.classList.remove("is-active"));
      tab.classList.add("is-active");
      const cfg = routeConfigs[tab.getAttribute("data-mode")] || routeConfigs.accessible;
      if (mapRouteTitle) mapRouteTitle.textContent = cfg.title;
      if (mapRouteDesc) mapRouteDesc.textContent = cfg.desc;
      if (mapActivePath) {
        mapActivePath.setAttribute("d", cfg.d);
        mapActivePath.setAttribute("stroke", cfg.color);
      }
    });
  });

  // 8. Desktop Custom Cursor & Magnetic Buttons
  if (finePointer && !prefersReduced) {
    const dot = document.querySelector(".cursor-dot");
    const ring = document.querySelector(".cursor-ring");
    let mx = -100, my = -100, rx = -100, ry = -100;
    window.addEventListener("pointermove", (e) => {
      mx = e.clientX;
      my = e.clientY;
      document.body.classList.add("cursor-active");
      if (dot) dot.style.transform = `translate3d(${mx - 4}px, ${my - 4}px, 0)`;
    });
    function animateRing() {
      rx += (mx - rx) * 0.18;
      ry += (my - ry) * 0.18;
      if (ring) ring.style.transform = `translate3d(${rx - 17}px, ${ry - 17}px, 0)`;
      requestAnimationFrame(animateRing);
    }
    requestAnimationFrame(animateRing);
    document.querySelectorAll("a, button, .tour-step").forEach((el) => {
      el.addEventListener("pointerenter", () => document.body.classList.add("cursor-hover"));
      el.addEventListener("pointerleave", () => document.body.classList.remove("cursor-hover"));
    });
    document.querySelectorAll(".btn-magnetic").forEach((btn) => {
      btn.addEventListener("pointermove", (e) => {
        const r = btn.getBoundingClientRect();
        const dx = (e.clientX - (r.left + r.width / 2)) * 0.12;
        const dy = (e.clientY - (r.top + r.height / 2)) * 0.12;
        btn.style.transform = `translate3d(${dx.toFixed(1)}px, ${dy.toFixed(1)}px, 0)`;
      });
      btn.addEventListener("pointerleave", () => {
        btn.style.transform = "";
      });
    });
  }
})();
