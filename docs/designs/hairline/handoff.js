/**
 * Handoff: a phone lying on a low TV stand sends one photo to the TV behind it.
 * The photo is a thin card on an arc from the phone's screen to the TV's: lying
 * flat on the phone at the start, standing upright against the screen at the
 * end. The pointer, read on the stand's top (which never moves), picks how far
 * along the card is; a spring carries it there. At rest the card has just lifted
 * off the phone. The slider is how high the arc rises.
 *
 * The pattern: one continuous value, a spring, a hit test on a fixed plane.
 */
const {
  Cam, clamp, facing, fit, lerp, open, poly, prism, proj, rings, ringAt, rrect, rad, seg, unproj,
  spring, stepS, disposer, mk, pointer, put, register, solid, fillet, reflect,
} = HL;

// The stand, the TV standing on it at the back, a foot under the TV, and the phone lying in front.
const ST = [-6, -2, 156, 62, 0, 10];
const FOOT = [58, 2, 92, 14, 10, 14];
const TV = [18, 6, 132, 11, 14, 90];
const PH = [92, 28, 112, 54, 10, 12.4];
// Where the card's centre starts (on the phone's screen) and ends (on the TV's screen).
const A = [102, 41, 15], B = [75, 13, 52];
const CW = 16, CH = 11, TK = 1.4, REST_T = 0.22;

/** The card's corners and picture in its own plane, u across, v up the photo. */
const CARD = fillet([[-CW, -CH], [CW, -CH], [CW, CH], [-CW, CH]], [2, 2, 2, 2]);
const RIDGE = [[-12, -6.5], [-5, 2], [-1.5, -2], [4.5, 5], [12, -6.5]];

function mount({ stage, svg, read }, value) {
  const bag = disposer();
  let peak = value;

  const C = Cam(45, 0.5, 1.6);
  const hi = 46;
  fit(C, [[ST[0], ST[1], 0], [ST[2], ST[3], 0], [ST[2], ST[1], 0], [ST[0], ST[3], 0], [TV[0], TV[1], TV[5]], [TV[2], TV[1], TV[5]],
    [lerp(A[0], B[0], 0.5), lerp(A[1], B[1], 0.5), lerp(A[2], B[2], 0.5) + hi + CH]], 200, 168);
  const P = proj(C), front = facing(C);

  const g = mk("g", {}, svg);

  // The stand: a low slab, rounded, its top edge one crease.
  const [sRing, sIn] = rings(ST[0], ST[1], ST[2], ST[3], 6, 1.8);
  reflect(svg, g, P, front, sRing, 0, 12);
  put(solid(g), prism(P, front, sRing, sIn, ST[4], ST[5]));

  // The TV's foot, then the TV: a thin upright panel, and its screen, a dim line set into the face toward us.
  const [fRing, fIn] = rings(FOOT[0], FOOT[1], FOOT[2], FOOT[3], 3, 1);
  put(solid(g), prism(P, front, fRing, fIn, FOOT[4], FOOT[5]));
  const [tRing, tIn] = rings(TV[0], TV[1], TV[2], TV[3], 2.4, 0.8);
  put(solid(g), prism(P, front, tRing, tIn, TV[4], TV[5]));
  const screen = rrect(TV[0] + 5, TV[4] + 5, TV[2] - 5, TV[5] - 5, 3, 5).map((q) => P(q.u, TV[3] + 0.05, q.v));
  mk("path", { d: poly(screen), class: "nf lo" }, g);

  // The phone, lying flat, and its screen.
  const [pRing, pIn] = rings(PH[0], PH[1], PH[2], PH[3], 3.2, 1);
  put(solid(g), prism(P, front, pRing, pIn, PH[4], PH[5]));
  const pScreen = rrect(PH[0] + 2, PH[1] + 2.5, PH[2] - 2, PH[3] - 2.5, 2, 4);
  mk("path", { d: poly(ringAt(P, pScreen, PH[5] + 0.05)), class: "nf lo" }, g);

  // The card, last: it floats above everything it passes.
  const cardG = mk("g", {}, g);
  const back = mk("path", { class: "lo" }, cardG);
  const face = mk("path", { class: "sil hi" }, cardG);
  const pic = mk("path", { class: "nf lo" }, cardG);

  /** The card at t (0 on the phone, 1 on the screen): it rises on the arc and turns from flat to upright. */
  function draw(t) {
    const th = rad(90 * t);
    const c = [lerp(A[0], B[0], t), lerp(A[1], B[1], t), lerp(A[2], B[2], t) + Math.sin(Math.PI * t) * peak];
    // up the photo: from pointing to the back (lying flat) to pointing up (standing)
    const up = [0, -Math.cos(th), Math.sin(th)], nrm = [0, Math.sin(th), Math.cos(th)];
    const at = (u, v, off) => P(c[0] + u, c[1] + v * up[1] - off * nrm[1], c[2] + v * up[2] - off * nrm[2]);
    back.setAttribute("d", poly(CARD.map(([u, v]) => at(u, v, TK))));
    face.setAttribute("d", poly(CARD.map(([u, v]) => at(u, v, 0))));
    pic.setAttribute("d", open(RIDGE.map(([u, v]) => at(u, v, 0))) + seg(at(-CW + 2.5, -CH + 2.5, 0), at(CW - 2.5, -CH + 2.5, 0)));
  }

  const t = spring(REST_T);
  draw(REST_T);
  let last = -1, lastPeak = peak;
  const L = register(stage, (dt) => {
    const moving = stepS(t, dt);
    if (Math.abs(t.x - last) > 1e-4 || peak !== lastPeak) {
      draw(clamp(t.x, 0, 1));
      last = t.x;
      lastPeak = peak;
    }
    return moving;
  });
  bag.add(L.unregister);

  // The pointer on the stand's top, a plane that never moves, read along the line from the phone to the TV.
  const dx = B[0] - A[0], dy = B[1] - A[1], len2 = dx * dx + dy * dy;
  function along([sx, sy]) {
    const [x, y] = unproj(C, sx, sy, ST[5]);
    if (x < ST[0] || x > ST[2] || y < ST[1] - 10 || y > ST[3] + 6) return -1;
    return clamp(((x - A[0]) * dx + (y - A[1]) * dy) / len2, 0, 1);
  }
  function setAt(v) {
    t.t = v < 0 ? REST_T : v;
    read.textContent = v < 0 ? "rest" : "photo " + Math.round(v * 100) + "%";
    L.wake();
  }

  bag.add(pointer(stage, { move: (p) => setAt(along(p)), leave: () => setAt(-1) }));
  bag.add(() => svg.replaceChildren());

  return {
    set: (v) => { peak = v; L.wake(); },
    destroy: bag.dispose,
  };
}

hairline({
  name: "handoff",
  means: "A phone on the TV stand sends a photo: the pointer slides it along its arc, from the phone's screen to the TV's.",
  rules: [1, 5, 8, 9],
  range: [8, 24, 44],
  tour: [[250, 190], [200, 160], [150, 140], null],
  mount,
});
