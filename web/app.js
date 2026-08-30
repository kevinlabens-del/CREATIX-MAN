(() => {
  const animations = {
    walker: ["THE WALKER", "Il traverse tranquillement l'écran, regarde autour de lui et te salue."],
    fall: ["THE FALL", "Il tombe, vérifie que personne n'a rien vu, puis repart comme si de rien n'était."],
    "windows-panic": ["WINDOWS PANIC", "Une mini-panique rétro inspirée des vieilles fenêtres Windows."],
    "pixel-attack": ["PIXEL ATTACK", "Un nuage de pixels incontrôlables poursuit CREATIX'MAN."],
    climber: ["THE CLIMBER", "CREATIX'MAN escalade le bord de l'écran avec une corde pixelisée."],
    versus: ["CREATIX'MAN VS CREATIX'MAN", "Deux personnages se disputent un pixel avant de faire la paix."]
  };
  const validId = /^[a-z0-9][a-z0-9-]{0,47}$/;
  const queryId = new URLSearchParams(location.search).get("animation") || "walker";
  const id = validId.test(queryId) ? queryId : "walker";
  const details = animations[id] || ["CREATIX'MAN MYSTÈRE", "Cette animation sera révélée par une version compatible de l'application."];

  document.querySelector("#animation-name").textContent = details[0];
  document.querySelector("#animation-description").textContent = details[1];
  document.querySelector("#open-app").href = `creatixman://man/${id}`;
  document.title = `${details[0]} — CREATIX'MAN`;
})();
