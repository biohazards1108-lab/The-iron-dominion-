/* Original, locally generated Iron Dominion ambience and cinematic effects.
   Audio starts only after an explicit user gesture; no external track or tracker. */
(() => {
  "use strict";
  const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const finePointer = window.matchMedia("(hover:hover) and (pointer:fine)").matches;
  const root = document.documentElement;

  if (finePointer && !reduceMotion) {
    const ring = document.createElement("span"); ring.className = "id-cursor";
    const dot = document.createElement("span"); dot.className = "id-cursor-dot";
    document.body.append(ring, dot);
    let lastSpark = 0;
    window.addEventListener("pointermove", event => {
      ring.style.left = dot.style.left = event.clientX + "px";
      ring.style.top = dot.style.top = event.clientY + "px";
      ring.classList.add("is-visible"); dot.classList.add("is-visible");
      const target = event.target.closest("a,button,[role=tab]");
      ring.classList.toggle("is-hover", Boolean(target));
      if (event.timeStamp - lastSpark > 75) {
        lastSpark = event.timeStamp;
        const spark = document.createElement("i"); spark.className = "id-spark";
        spark.style.left = event.clientX + "px"; spark.style.top = event.clientY + "px";
        spark.style.setProperty("--dx", (Math.random()*24-12) + "px");
        spark.style.setProperty("--dy", (Math.random()*24+10) + "px");
        document.body.append(spark); spark.addEventListener("animationend", () => spark.remove(), {once:true});
      }
    }, {passive:true});
    document.addEventListener("pointerleave", () => {ring.classList.remove("is-visible");dot.classList.remove("is-visible")});
    document.addEventListener("pointerdown", () => {ring.style.transform="translate(-50%,-50%) scale(.78)";setTimeout(()=>ring.style.transform="translate(-50%,-50%)",120)});
  }

  const hero = document.querySelector(".hero");
  if (hero && finePointer && !reduceMotion) hero.addEventListener("pointermove", event => {
    const rect=hero.getBoundingClientRect();
    hero.style.setProperty("--pointer-x", ((event.clientX-rect.left)/rect.width*100)+"%");
    hero.style.setProperty("--pointer-y", ((event.clientY-rect.top)/rect.height*100)+"%");
  }, {passive:true});

  // Tab switching gets a quick cinematic transition while preserving keyboard support.
  document.querySelectorAll('[role="tab"][data-tab]').forEach(tab => {
    tab.addEventListener("click", () => {
      const panel = document.querySelector('[data-panel="'+tab.dataset.tab+'"]');
      if (!panel || reduceMotion) return;
      panel.animate([{opacity:.35,transform:"translateY(10px)"},{opacity:1,transform:"translateY(0)"}],
        {duration:360,easing:"cubic-bezier(.2,.7,.2,1)"});
    });
  });

  // A short title sequence is shown once per tab session. Skip is always available.
  if (document.body.classList.contains("home-page") && !reduceMotion) {
    let alreadySeen=false;
    try { alreadySeen=sessionStorage.getItem("id-intro-seen")==="1"; } catch {}
    if (!alreadySeen) {
      const scene=document.createElement("section");
      scene.className="id-cutscene"; scene.setAttribute("role","dialog"); scene.setAttribute("aria-label","Iron Dominion opening cinematic");
      scene.innerHTML='<button class="id-scene-skip" type="button">SKIP INTRO ✕</button><div class="id-scene-content"><div class="id-scene-sigil"><span>✧</span></div><p class="id-scene-kicker">Before the first kingdom had a name</p><h1 class="id-scene-title">IRON <em>DOMINION</em></h1><div class="id-scene-rule"></div><p class="id-scene-copy">From the silence before creation, a spark was shaped into a world. Its makers vanished. Their work remained. And beneath the oldest stone, something still remembers.</p></div>';
      document.body.append(scene);
      let closed=false;
      const close=()=>{if(closed)return;closed=true;try{sessionStorage.setItem("id-intro-seen","1")}catch{}scene.classList.add("is-leaving");setTimeout(()=>scene.remove(),850)};
      scene.querySelector("button").addEventListener("click",close);
      scene.addEventListener("click",event=>{if(event.target===scene)close()});
      setTimeout(close,6300);
    }
  }

  // Soft original medieval-inspired soundscape synthesized in-browser.
  // No vocals, no remote audio, no autoplay; gain remains deliberately low.
  const music=document.createElement("button");
  music.className="id-music";music.type="button";music.setAttribute("aria-pressed","false");
  music.innerHTML='<span class="bars" aria-hidden="true"><i></i><i></i><i></i><i></i></span><span>PLAY DOMINION AMBIENCE</span>';
  document.body.append(music);
  let audio=null, master=null, timer=null, step=0, active=false;
  const notes=[146.83,174.61,220,196,164.81,146.83,130.81,164.81,196,220,174.61,146.83];
  function tone(freq,start,duration,volume,type="sine"){
    const osc=audio.createOscillator(), gain=audio.createGain();
    osc.type=type;osc.frequency.setValueAtTime(freq,start);
    gain.gain.setValueAtTime(.0001,start);gain.gain.exponentialRampToValueAtTime(volume,start+.07);
    gain.gain.exponentialRampToValueAtTime(.0001,start+duration);
    osc.connect(gain);gain.connect(master);osc.start(start);osc.stop(start+duration+.03);
  }
  function chord(){
    if(!active||!audio)return;
    const now=audio.currentTime, rootNote=notes[step%notes.length];
    // Warm low strings and a delicate plucked fifth/upper note: instrumental only.
    tone(rootNote/2,now,3.8,.022,"triangle");
    tone(rootNote*1.5,now+.03,2.7,.012,"sine");
    tone(rootNote*2,now+.08,2.1,.008,"triangle");
    const pluck=[1,1.25,1.5,2][step%4];
    tone(rootNote*pluck*2,now+.16,1.05,.018,"triangle");
    if(step%3===0)tone(rootNote*3,now+.42,.8,.009,"sine");
    step++;
  }
  music.addEventListener("click",async()=>{
    try{
      if(!audio){
        const AudioCtx=window.AudioContext||window.webkitAudioContext;
        if(!AudioCtx){music.querySelector("span:last-child").textContent="AUDIO NOT SUPPORTED";return}
        audio=new AudioCtx();master=audio.createGain();master.gain.value=.24;master.connect(audio.destination);
      }
      if(!active){
        await audio.resume();active=true;chord();timer=window.setInterval(chord,2200);
        music.setAttribute("aria-pressed","true");music.querySelector("span:last-child").textContent="DOMINION AMBIENCE · ON";
      }else{
        active=false;window.clearInterval(timer);await audio.suspend();
        music.setAttribute("aria-pressed","false");music.querySelector("span:last-child").textContent="PLAY DOMINION AMBIENCE";
      }
    }catch{music.querySelector("span:last-child").textContent="AUDIO UNAVAILABLE"}
  });
})();
