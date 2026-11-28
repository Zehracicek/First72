(function () {
  const DATA = window.TRY_DATA;
  const SAMPLE_CHECKS = [
    "chk_b_plan", "chk_b_water", "chk_b_food", "chk_b_meds", "chk_b_light", "chk_b_docs",
    "chk_d_safe", "chk_d_comms", "chk_d_battery", "chk_d_water", "chk_a_injuries", "chk_a_hazards",
  ];
  const SAMPLE_KIT = [
    "kit_water_bottles", "kit_food_bars", "kit_canned", "kit_can_opener", "kit_first_aid",
    "kit_meds", "kit_flashlight", "kit_batteries", "kit_whistle", "kit_hygiene", "kit_docs",
  ];
  const FAMILY = {
    members: [
      ["Zehra Çiçek", "family_rel_self", "1111", "Keeps the go-bag by the apartment door."],
      ["Kerem Yılmaz", "family_rel_spouse", "2222", "Works in Karaköy. Leaves on foot if transit stops."],
      ["Deniz Yılmaz", "family_rel_child", "", "Age 8. Blue inhaler is in the go-bag front pocket. School releases only to Zehra or Kerem."],
      ["Ayşe Demir", "family_rel_parent", "4444", "Grandmother. Lives two streets away. Needs help on stairs."],
    ],
    primary: ["Moda Park, main gate", "Moda Caddesi, Kadıköy, Istanbul", "If phones fail, wait by the fountain. Do not stay inside the building."],
    secondary: ["School courtyard", "Caferağa, Kadıköy, Istanbul", "Use this only if the park is closed or unsafe."],
    outName: "Leyla Demir",
    outPhone: "5555",
    method: "Text first, then a phone call. Do not count on social media.",
    notes: "Sample household for the First72 demo — not a real family. Gas shutoff is beside the kitchen door. Use the stairs, not the elevator.",
  };
  const WEB = {
    en: {
      kicker: "Browser demo",
      lead: "Try First72 here. Nothing to install and no code to download. The household is fictional.",
      note: "Guides, the checklist, the kit, and the family plan work in this page. The live AI model does not: replies in the Android app come from Firebase AI Logic and are labeled on-device or cloud. This page never invents a model answer, and it never places a call.",
      bannerTitle: "Demo mode",
      bannerBody: "Sample household in Kadıköy. Not a real family. Phone fields are placeholders.",
      openTour: "Open the tour",
      tourTitle: "Try these eight stops",
      tourBody: "Each stop opens a real screen in this demo. Nothing here starts an emergency.",
      aiNotice: "This browser demo does not send your question to a model. In the Android app the same question goes to Firebase AI Logic, and the reply is labeled On-device or Cloud.",
      openGuide: "Open the offline guide",
      sosWeb: "In the Android app, holding this button opens the phone dialer for 112 so you can confirm the call. First72 does not place the call. This browser demo stops here, so nobody is called.",
      close: "Close",
      reset: "Restore the sample household",
      about: "This page is a try-out of the offline screens. Language choice stays in this browser only.",
      send: "Send",
      you: "You",
      notice: "Notice",
    },
    tr: {
      kicker: "Tarayıcı demosu",
      lead: "First72’yi burada dene. Kurulum yok, kod indirme yok. Hane kurgusal.",
      note: "Rehberler, kontrol listesi, çanta ve aile planı bu sayfada çalışır. Canlı yapay zeka modeli çalışmaz: Android uygulamasındaki yanıtlar Firebase AI Logic’ten gelir ve cihaz veya bulut olarak işaretlenir. Bu sayfa model yanıtı uydurmaz ve arama başlatmaz.",
      bannerTitle: "Demo modu",
      bannerBody: "Kadıköy’de örnek bir hane. Gerçek bir aile değil. Telefonlar yer tutucu.",
      openTour: "Turu aç",
      tourTitle: "Şu sekiz durağı dene",
      tourBody: "Her durak bu demoda gerçek bir ekran açar. Burada acil durum başlamaz.",
      aiNotice: "Bu tarayıcı demosu sorunu bir modele göndermez. Android uygulamasında aynı soru Firebase AI Logic’e gider ve yanıt Cihaz veya Bulut olarak işaretlenir.",
      openGuide: "Çevrimdışı rehberi aç",
      sosWeb: "Android uygulamasında bu düğmeyi basılı tutmak, aramayı sen onaylayasın diye 112 için telefon çeviricisini açar. First72 aramayı kendisi yapmaz. Bu tarayıcı demosu burada durur; kimse aranmaz.",
      close: "Kapat",
      reset: "Örnek haneyi geri yükle",
      about: "Bu sayfa çevrimdışı ekranların denemesidir. Dil seçimi yalnızca bu tarayıcıda kalır.",
      send: "Gönder",
      you: "Sen",
      notice: "Bilgi",
    },
  };
  const TOUR = [
    ["home", "demo_stop_home_title", "demo_stop_home_body"],
    ["guide/earthquake", "demo_stop_guide_title", "demo_stop_guide_body"],
    ["checklist", "demo_stop_checklist_title", "demo_stop_checklist_body"],
    ["kit", "demo_stop_kit_title", "demo_stop_kit_body"],
    ["family", "demo_stop_family_title", "demo_stop_family_body"],
    ["hours", "demo_stop_hours_title", "demo_stop_hours_body"],
    ["sos", "demo_stop_sos_title", "demo_stop_sos_body"],
    ["ai", "demo_stop_ai_title", "demo_stop_ai_body"],
  ];

  const storeKey = "first72-browser-demo";
  const saved = readStore();
  const state = {
    lang: saved.lang || ((navigator.language || "").toLowerCase().startsWith("tr") ? "tr" : "en"),
    checks: new Set(saved.checks || SAMPLE_CHECKS),
    kit: new Set(saved.kit || SAMPLE_KIT),
    phase: "during",
    messages: [],
    draft: "",
    modal: null,
    checkIn: saved.checkIn || null,
    tour: new Set(saved.tour || []),
    hold: 0,
  };

  const phone = document.getElementById("phone");
  document.getElementById("lang-en").addEventListener("click", function () { setLang("en"); });
  document.getElementById("lang-tr").addEventListener("click", function () { setLang("tr"); });
  window.addEventListener("hashchange", paint);
  paint();

  function readStore() {
    try { return JSON.parse(localStorage.getItem(storeKey) || "{}"); }
    catch (error) { return {}; }
  }

  function persist() {
    localStorage.setItem(storeKey, JSON.stringify({
      lang: state.lang,
      checks: [...state.checks],
      kit: [...state.kit],
      checkIn: state.checkIn,
      tour: [...state.tour],
    }));
  }

  function setLang(lang) {
    state.lang = lang;
    persist();
    paint();
  }

  function t(key) {
    const pack = DATA[state.lang] || {};
    if (pack[key]) return pack[key];
    return DATA.en[key] || key;
  }

  function w(key) { return WEB[state.lang][key]; }

  function format(template) {
    const args = Array.prototype.slice.call(arguments, 1);
    return String(template).replace(/%(\d+)\$[sd]/g, function (_, index) {
      return args[Number(index) - 1] == null ? "" : String(args[Number(index) - 1]);
    }).replace(/%%/g, "%");
  }

  function esc(value) {
    return String(value).replace(/[&<>"']/g, function (ch) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch];
    });
  }

  function route() {
    const raw = (location.hash || "#/home").replace(/^#\/?/, "");
    return raw || "home";
  }

  function go(next) {
    if (TOUR.some(function (stop) { return stop[0] === next; })) state.tour.add(next);
    persist();
    if (route() === next) paint();
    else location.hash = "#/" + next;
  }

  function percent(done, total) {
    if (!total) return 0;
    return Math.round((done * 100) / total);
  }

  function checklistDone() {
    return DATA.checklist.filter(function (item) { return state.checks.has(item.id); }).length;
  }

  function kitDone() {
    return DATA.kit.filter(function (item) { return state.kit.has(item.id); }).length;
  }

  function safetyIndex() {
    const checklistPct = percent(checklistDone(), DATA.checklist.length);
    const kitPct = percent(kitDone(), DATA.kit.length);
    return Math.round((checklistPct + kitPct) / 2);
  }

  function guideForQuestion(text) {
    const q = text.toLowerCase();
    if (q.includes("flood") || q.includes("sel")) return "flood";
    if (q.includes("fire") || q.includes("yangın") || q.includes("yangin")) return "fire";
    if (q.includes("72")) return "first_72_hours";
    if (q.includes("quake") || q.includes("deprem") || q.includes("earth")) return "earthquake";
    return null;
  }

  function paintIntro() {
    document.documentElement.lang = state.lang;
    document.getElementById("kicker").textContent = w("kicker");
    document.getElementById("lead").textContent = w("lead");
    document.getElementById("note").textContent = w("note");
    document.getElementById("lang-en").setAttribute("aria-pressed", state.lang === "en" ? "true" : "false");
    document.getElementById("lang-tr").setAttribute("aria-pressed", state.lang === "tr" ? "true" : "false");
    document.title = state.lang === "tr" ? "First72 — demoyu dene" : "First72 — try the demo";
  }

  function shell(title, body, showNav) {
    const current = route().split("/")[0];
    const nav = [
      ["home", t("nav_home")],
      ["guides", t("nav_guides")],
      ["checklist", t("nav_checklist")],
      ["ai", t("nav_ai")],
      ["settings", t("nav_settings")],
    ];
    const back = route() !== "home";
    return (
      '<header class="topbar">' +
        (back ? '<button class="back" type="button" data-go="back" aria-label="' + esc(t("cd_back")) + '">←</button>' : "") +
        "<h2>" + esc(title) + "</h2>" +
      "</header>" +
      '<div class="sheet">' + body + "</div>" +
      (showNav === false ? "" :
        '<nav class="bottombar">' + nav.map(function (item) {
          return '<button type="button" data-go="' + item[0] + '"' +
            (current === item[0] ? ' aria-current="page"' : "") + ">" + esc(item[1]) + "</button>";
        }).join("") + "</nav>") +
      modalHtml()
    );
  }

  function modalHtml() {
    if (!state.modal) return "";
    return (
      '<div class="modal" role="dialog" aria-modal="true">' +
        '<div class="card">' +
          "<strong>" + esc(state.modal.title) + "</strong>" +
          "<p>" + esc(state.modal.body) + "</p>" +
          '<button class="primary" type="button" data-go="close-modal">' + esc(w("close")) + "</button>" +
        "</div>" +
      "</div>"
    );
  }

  function homeHtml() {
    const done = checklistDone();
    const total = DATA.checklist.length;
    const pct = percent(done, total);
    const status = pct >= 100 ? ["home_status_ready_title", "home_status_ready_body"]
      : pct >= 40 ? ["home_status_partial_title", "home_status_partial_body"]
      : ["home_status_low_title", "home_status_low_body"];
    return (
      '<p class="greeting">' + esc(format(t("home_greeting"), "Zehra Çiçek")) + "</p>" +
      '<p class="tagline">' + esc(t("home_tagline")) + "</p>" +
      '<section class="banner">' +
        "<strong>" + esc(w("bannerTitle")) + "</strong>" +
        "<span>" + esc(w("bannerBody")) + "</span>" +
        '<button class="primary" type="button" data-go="tour">' + esc(w("openTour")) + "</button>" +
      "</section>" +
      '<button class="card" type="button" data-go="checklist">' +
        "<strong>" + esc(t(status[0])) + "</strong>" +
        "<p class=\"muted\">" + esc(t(status[1])) + "</p>" +
        "<div class=\"meter\"><span style=\"width:" + pct + "%\"></span></div>" +
        "<strong>" + pct + "% · " + done + "/" + total + "</strong>" +
      "</button>" +
      '<div class="grid2">' +
        tile("ai", "navy", "home_action_ai", "home_action_ai_sub") +
        tile("guides", "orange", "home_action_guides", "home_action_guides_sub") +
        tile("family", "green", "home_action_family", "home_action_family_sub") +
        tile("sos", "red", "home_action_112", "home_action_112_sub") +
      "</div>" +
      linkRow("hours", t("home_safe_life_title"), t("home_safe_life_subtitle")) +
      linkRow("checklist", t("nav_checklist"), t("home_link_checklist_subtitle")) +
      linkRow("kit", t("home_link_kit_title"), t("home_link_kit_subtitle")) +
      linkRow("guide/earthquake", t("guide_earthquake_title"), t("home_hazard_quick_subtitle"))
    );
  }

  function tile(dest, color, titleKey, subKey) {
    return '<button class="tile ' + color + '" type="button" data-go="' + dest + '"><b>' +
      esc(t(titleKey)) + "</b><span>" + esc(t(subKey)) + "</span></button>";
  }

  function linkRow(dest, title, subtitle) {
    return '<button class="row card" type="button" data-go="' + dest + '"><strong>' +
      esc(title) + '</strong><br><small>' + esc(subtitle) + "</small></button>";
  }

  function guidesHtml() {
    return DATA.guides.map(function (guide) {
      return '<button class="guide-card" type="button" data-go="guide/' + guide.id + '"><strong>' +
        esc(t(guide.title)) + "</strong><br><small>" + esc(t(guide.summary)) + "</small></button>";
    }).join("");
  }

  function guideHtml(id) {
    const guide = DATA.guides.find(function (item) { return item.id === id; }) || DATA.guides[0];
    const phases = ["before", "during", "after"];
    const steps = guide[state.phase] || guide.during;
    return (
      "<p>" + esc(t(guide.summary)) + "</p>" +
      '<div class="chips">' + phases.map(function (phase) {
        return '<button type="button" data-phase="' + phase + '" aria-pressed="' +
          (state.phase === phase ? "true" : "false") + '">' + esc(t("phase_" + phase)) + "</button>";
      }).join("") + "</div>" +
      '<ol class="step">' + steps.map(function (key) { return "<li>" + esc(t(key)) + "</li>"; }).join("") + "</ol>"
    );
  }

  function checksHtml(items, selected, kind) {
    const groups = [];
    const seen = {};
    items.forEach(function (item) {
      const group = item.phase || item.category;
      if (!seen[group]) {
        seen[group] = [];
        groups.push([group, seen[group]]);
      }
      seen[group].push(item);
    });
    return groups.map(function (pair) {
      const labelKey = pair[1][0].phase ? "phase_" + pair[0] : "kit_category_" + pair[0];
      return "<h3>" + esc(t(labelKey)) + "</h3>" + pair[1].map(function (item) {
        const on = selected.has(item.id);
        return '<button class="check" type="button" data-toggle="' + kind + ":" + item.id +
          '" aria-pressed="' + (on ? "true" : "false") + '"><span class="box">' + (on ? "✓" : "") +
          "</span><span><strong>" + esc(t(item.title)) + "</strong><br><small>" +
          esc(t(item.detail)) + "</small></span></button>";
      }).join("");
    }).join("");
  }

  function familyHtml() {
    const members = FAMILY.members.map(function (member) {
      return '<article class="member"><strong>' + esc(member[0]) + "</strong><br><small>" +
        esc(t(member[1])) + (member[2] ? " · " + esc(member[2]) : "") + "</small><p>" +
        esc(member[3]) + "</p></article>";
    }).join("");
    return members +
      '<article class="card"><strong>' + esc(t("family_meeting_primary")) + "</strong><p>" +
        esc(FAMILY.primary[0]) + "<br>" + esc(FAMILY.primary[1]) + "</p><small>" + esc(FAMILY.primary[2]) + "</small></article>" +
      '<article class="card"><strong>' + esc(t("family_meeting_secondary")) + "</strong><p>" +
        esc(FAMILY.secondary[0]) + "<br>" + esc(FAMILY.secondary[1]) + "</p><small>" + esc(FAMILY.secondary[2]) + "</small></article>" +
      '<article class="card"><strong>' + esc(t("family_comms_out_name")) + "</strong><p>" +
        esc(FAMILY.outName) + " · " + esc(FAMILY.outPhone) + "</p><small>" + esc(FAMILY.method) + "</small></article>" +
      '<article class="card"><p>' + esc(FAMILY.notes) + "</p></article>";
  }

  function hoursHtml() {
    return '<p class="muted">' + esc(t("first72_screen_subtitle")) + "</p>" +
      DATA.needs.map(function (need) {
        return '<article class="card"><strong>' + esc(t(need.title)) + "</strong><p>" + esc(t(need.detail)) + "</p></article>";
      }).join("") +
      '<button class="primary" type="button" data-go="guide/first_72_hours">' + esc(t("first72_open_guide_button")) + "</button>";
  }

  function sosHtml() {
    return (
      '<p class="warn">' + esc(t("sos_call_now_instruction")) + "</p>" +
      '<p class="index">' + safetyIndex() + "</p>" +
      "<p>" + esc(format(t("sos_safety_index"), safetyIndex())) + "</p>" +
      '<p class="muted">' + esc(t("sos_index_subtitle")) + "</p>" +
      '<button class="hold" type="button" id="hold">' + esc(state.hold ? format(t("sos_keep_holding"), state.hold) : t("sos_hold_label")) + "</button>" +
      '<p class="muted">' + esc(t("sos_no_auto_call")) + "</p>" +
      '<button class="secondary" type="button" data-go="check-in">' +
        esc(state.checkIn ? t("sos_checked_in_now") : t("sos_tap_check_in")) + "</button>" +
      '<button class="row card" type="button" data-go="family"><strong>' + esc(t("sos_open_family_plan")) + "</strong></button>" +
      '<p class="muted">' + esc(t("sos_privacy_footnote")) + "</p>"
    );
  }

  function aiHtml() {
    const starters = [
      ["ai_starter_earthquake", "What should I do during an earthquake?"],
      ["ai_starter_flood", "How can I stay safe during a flood?"],
      ["ai_starter_first72", "What matters most in the first 72 hours?"],
      ["ai_starter_kit", "How do I prepare an emergency kit?"],
      ["ai_starter_fire", "Safe behaviors during a fire"],
    ];
    const bubbles = state.messages.map(function (message) {
      return '<div class="bubble ' + message.role + '"><small>' +
        esc(message.role === "you" ? w("you") : w("notice")) + "</small><br>" + esc(message.text) +
        (message.guide ? '<br><button class="secondary" type="button" data-go="guide/' + message.guide + '">' +
          esc(w("openGuide")) + "</button>" : "") +
        "</div>";
    }).join("");
    return (
      '<p class="muted">' + esc(t("ai_subtitle")) + "</p>" +
      '<div class="bubble notice"><small>' + esc(w("notice")) + "</small><br>" + esc(t("ai_greeting_bubble")) + "</div>" +
      bubbles +
      "<h3>" + esc(t("ai_starter_heading")) + "</h3>" +
      '<div class="chips">' + starters.map(function (item) {
        return '<button type="button" data-ask="' + esc(t(item[0])) + '">' + esc(t(item[0])) + "</button>";
      }).join("") + "</div>" +
      '<form class="composer" id="ask-form">' +
        '<input id="ask-input" name="q" maxlength="400" placeholder="' + esc(t("ai_input_placeholder")) + '" value="' + esc(state.draft) + '">' +
        '<button class="primary" type="submit" style="width:auto">' + esc(w("send")) + "</button>" +
      "</form>"
    );
  }

  function settingsHtml() {
    return (
      '<article class="card"><strong>' + esc(t("settings_language")) + "</strong>" +
        '<div class="chips" style="margin-top:8px">' +
          '<button type="button" data-lang="en" aria-pressed="' + (state.lang === "en" ? "true" : "false") + '">English</button>' +
          '<button type="button" data-lang="tr" aria-pressed="' + (state.lang === "tr" ? "true" : "false") + '">Türkçe</button>' +
        "</div></article>" +
      '<article class="card"><p>' + esc(w("about")) + "</p></article>" +
      '<button class="secondary" type="button" data-go="reset">' + esc(w("reset")) + "</button>"
    );
  }

  function tourHtml() {
    return "<p>" + esc(w("tourBody")) + "</p>" + TOUR.map(function (stop, index) {
      const seen = state.tour.has(stop[0]);
      return '<button class="row card" type="button" data-go="' + stop[0] + '"><strong>' +
        (seen ? "✓ " : (index + 1) + ". ") + esc(t(stop[1])) + "</strong><br><small>" +
        esc(t(stop[2])) + "</small></button>";
    }).join("");
  }

  function screen() {
    const current = route();
    if (current === "home") return shell("First72", homeHtml(), true);
    if (current === "guides") return shell(t("nav_guides"), guidesHtml(), true);
    if (current.indexOf("guide/") === 0) {
      const id = current.slice(6);
      const guide = DATA.guides.find(function (item) { return item.id === id; });
      return shell(guide ? t(guide.title) : t("title_guide"), guideHtml(id), false);
    }
    if (current === "checklist") return shell(t("nav_checklist"), checksHtml(DATA.checklist, state.checks, "check"), true);
    if (current === "kit") return shell(t("title_emergency_kit"), checksHtml(DATA.kit, state.kit, "kit"), false);
    if (current === "family") return shell(t("title_family_plan"), familyHtml(), false);
    if (current === "hours") return shell(t("title_first_72_hours"), hoursHtml(), false);
    if (current === "sos") return shell(t("sos_screen_title"), sosHtml(), false);
    if (current === "ai") return shell(t("title_ai_assistant"), aiHtml(), true);
    if (current === "settings") return shell(t("settings_title"), settingsHtml(), true);
    if (current === "tour") return shell(w("tourTitle"), tourHtml(), false);
    return shell("First72", homeHtml(), true);
  }

  function paint() {
    paintIntro();
    const scroller = phone.querySelector(".sheet");
    const y = scroller ? scroller.scrollTop : 0;
    const keepScroll = phone.dataset.keep === "1";
    phone.innerHTML = screen();
    phone.dataset.keep = "";
    const next = phone.querySelector(".sheet");
    if (keepScroll && next) next.scrollTop = y;
    bind();
  }

  function bind() {
    phone.querySelectorAll("[data-go]").forEach(function (node) {
      node.addEventListener("click", function () {
        const dest = node.getAttribute("data-go");
        if (dest === "back") { history.back(); return; }
        if (dest === "close-modal") { state.modal = null; paint(); return; }
        if (dest === "check-in") { state.checkIn = Date.now(); persist(); phone.dataset.keep = "1"; paint(); return; }
        if (dest === "reset") {
          state.checks = new Set(SAMPLE_CHECKS);
          state.kit = new Set(SAMPLE_KIT);
          state.tour = new Set();
          state.messages = [];
          state.checkIn = null;
          persist();
          go("home");
          return;
        }
        go(dest);
      });
    });
    phone.querySelectorAll("[data-phase]").forEach(function (node) {
      node.addEventListener("click", function () {
        state.phase = node.getAttribute("data-phase");
        phone.dataset.keep = "1";
        paint();
      });
    });
    phone.querySelectorAll("[data-toggle]").forEach(function (node) {
      node.addEventListener("click", function () {
        const parts = node.getAttribute("data-toggle").split(":");
        const bucket = parts[0] === "kit" ? state.kit : state.checks;
        if (bucket.has(parts[1])) bucket.delete(parts[1]);
        else bucket.add(parts[1]);
        persist();
        phone.dataset.keep = "1";
        paint();
      });
    });
    phone.querySelectorAll("[data-lang]").forEach(function (node) {
      node.addEventListener("click", function () { setLang(node.getAttribute("data-lang")); });
    });
    phone.querySelectorAll("[data-ask]").forEach(function (node) {
      node.addEventListener("click", function () { ask(node.getAttribute("data-ask")); });
    });
    const form = document.getElementById("ask-form");
    if (form) {
      form.addEventListener("submit", function (event) {
        event.preventDefault();
        const input = document.getElementById("ask-input");
        ask(input.value);
      });
    }
    const hold = document.getElementById("hold");
    if (hold) {
      let timer = null;
      let tick = null;
      const start = function (event) {
        event.preventDefault();
        state.hold = 8;
        hold.textContent = format(t("sos_keep_holding"), state.hold);
        tick = setInterval(function () {
          state.hold = Math.min(100, state.hold + 12);
          hold.textContent = format(t("sos_keep_holding"), state.hold);
        }, 120);
        timer = setTimeout(function () {
          clearInterval(tick);
          state.hold = 0;
          state.modal = { title: t("sos_dialog_call_title"), body: w("sosWeb") };
          paint();
        }, 900);
      };
      const cancel = function () {
        clearTimeout(timer);
        clearInterval(tick);
        if (state.hold && !state.modal) {
          state.hold = 0;
          hold.textContent = t("sos_hold_label");
        }
      };
      hold.addEventListener("pointerdown", start);
      hold.addEventListener("pointerup", cancel);
      hold.addEventListener("pointerleave", cancel);
      hold.addEventListener("pointercancel", cancel);
    }
  }

  function ask(text) {
    const question = String(text || "").trim();
    if (!question) return;
    const guide = guideForQuestion(question);
    state.messages.push({ role: "you", text: question });
    state.messages.push({
      role: "notice",
      text: w("aiNotice"),
      guide: guide,
    });
    state.draft = "";
    paint();
    const sheet = phone.querySelector(".sheet");
    if (sheet) sheet.scrollTop = sheet.scrollHeight;
  }
})();
