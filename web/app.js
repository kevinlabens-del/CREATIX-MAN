(() => {
  const animations = {
    walker: ["THE WALKER", "Une promenade de 30 secondes tourne au spectacle : portail, cascades et danse pixel."],
    fall: ["THE FALL", "Double chute, escalade d'icônes et fuite spectaculaire par un portail rétro."],
    "windows-panic": ["WINDOWS PANIC", "CREATIX'MAN escalade une avalanche de fausses fenêtres avant le grand bug final."],
    "pixel-attack": ["PIXEL ATTACK", "Une tempête de pixels le poursuit à travers portails, lasers et acrobaties."],
    climber: ["THE CLIMBER", "Le grand parcours sur sept icônes simulées, avec corde, chute et célébration."],
    versus: ["CREATIX'MAN VS CREATIX'MAN", "Deux personnages s'affrontent dans un duel acrobatique de plus de 30 secondes."]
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
