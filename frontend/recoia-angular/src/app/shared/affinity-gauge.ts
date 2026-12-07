import { Component, computed, input } from '@angular/core';

/**
 * Signature visuelle de RecoIA : le vecteur du profil (bleu) et celui de la formation (ambre).
 * L'angle dessiné est réel : θ = arccos(similarité cosinus). Plus il est petit, plus les contenus sont proches.
 */
@Component({
  selector: 'app-affinity-gauge',
  template: `
    <svg viewBox="0 0 120 92" role="img" [attr.aria-label]="label()">
      <path class="quadrant" d="M14 80 L102 80 A88 88 0 0 0 14 -8" />
      <path class="arc" [attr.d]="arc()" />
      <line class="profile" x1="14" y1="80" x2="104" y2="80" />
      <line class="formation" x1="14" y1="80" [attr.x2]="tip().x" [attr.y2]="tip().y" />
      <circle cx="14" cy="80" r="4" />
    </svg>
    <strong>{{ percent() }}<small> %</small></strong>
    <span class="muted">pertinence</span>
  `,
  styles: `
    :host { display: grid; justify-items: center; align-content: start; width: 128px; line-height: 1.1; }
    svg { width: 120px; height: 92px; overflow: visible; }
    .quadrant { fill: none; stroke: var(--line); stroke-width: 1; stroke-dasharray: 3 4; }
    line { stroke-width: 4; stroke-linecap: round; }
    .profile { stroke: var(--blue); }
    .formation { stroke: var(--amber); transition: all .6s ease; }
    .arc { fill: rgba(242, 161, 0, .18); stroke: none; }
    circle { fill: var(--ink); }
    strong { font-family: var(--display); font-size: 2rem; margin-top: 4px; }
    small { font-size: 1rem; }
    span { font-size: .8rem; }
  `,
})
export class AffinityGauge {
  readonly score = input.required<number>();
  readonly cosine = input.required<number>();

  readonly percent = computed(() => Math.round(this.score() * 100));
  private readonly angle = computed(() => Math.acos(Math.min(1, Math.max(0, this.cosine()))));
  readonly tip = computed(() => this.point(84));
  readonly arc = computed(() => {
    const end = this.point(36);
    return `M14 80 L50 80 A36 36 0 0 0 ${end.x} ${end.y} Z`;
  });
  readonly label = computed(
    () => `Pertinence ${this.percent()} %. Angle entre votre profil et la formation : ${Math.round((this.angle() * 180) / Math.PI)} degrés.`,
  );

  private point(radius: number) {
    return { x: 14 + radius * Math.cos(this.angle()), y: 80 - radius * Math.sin(this.angle()) };
  }
}
