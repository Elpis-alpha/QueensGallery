import type { Art as ArtKind, Product } from "../data";

// Simple illustrations that stand in until real photos are uploaded from the admin.
function Holly({ x, y, s = 1 }: { x: number; y: number; s?: number }) {
  return (
    <g transform={`translate(${x} ${y}) scale(${s})`}>
      <path d="M0 0 C-14 -4 -22 4 -30 -2 C-24 -8 -26 -16 -18 -20 C-14 -12 -6 -12 0 0Z" fill="#2F4A3A" />
      <path d="M0 0 C14 -4 22 4 30 -2 C24 -8 26 -16 18 -20 C14 -12 6 -12 0 0Z" fill="#3D5E4A" />
      <circle cx="-4" cy="-4" r="5" fill="#B3263A" />
      <circle cx="5" cy="-6" r="5" fill="#C8303F" />
      <circle cx="1" cy="3" r="5" fill="#9E1F31" />
    </g>
  );
}

function Cake() {
  return (
    <g>
      <ellipse cx="120" cy="150" rx="78" ry="14" fill="#000" opacity=".08" />
      <path d="M50 80 v58 a70 16 0 0 0 140 0 v-58" fill="#5A2E1E" />
      <ellipse cx="120" cy="80" rx="70" ry="16" fill="#F7EFE3" />
      <path d="M50 80 v10 c10 10 18 -2 26 8 c8 10 16 -4 24 6 c8 10 16 -4 24 6 c8 10 16 -6 24 4 c8 10 16 -4 24 4 c6 6 12 -2 18 -8 v-10" fill="#F7EFE3" />
      <g fill="#8A3B22">
        <circle cx="72" cy="118" r="3" /><circle cx="96" cy="128" r="2.5" /><circle cx="128" cy="122" r="3" />
        <circle cx="156" cy="130" r="2.5" /><circle cx="176" cy="116" r="2.5" /><circle cx="110" cy="140" r="2" />
      </g>
      <g fill="#C8963E">
        <circle cx="84" cy="136" r="2" /><circle cx="142" cy="138" r="2" /><circle cx="166" cy="140" r="1.8" />
      </g>
      <Holly x={120} y={78} s={1.1} />
    </g>
  );
}

function Basket({ tall }: { tall?: boolean }) {
  return (
    <g>
      <ellipse cx="120" cy="160" rx="84" ry="12" fill="#000" opacity=".08" />
      {/* items peeking out */}
      <rect x="62" y={tall ? 44 : 62} width="26" height={tall ? 70 : 52} rx="5" fill="#C8963E" />
      <rect x="66" y={tall ? 56 : 72} width="18" height="14" rx="2" fill="#FBF5EC" />
      <rect x="92" y={tall ? 30 : 50} width="14" height={tall ? 84 : 64} rx="4" fill="#5C1520" />
      <rect x="93" y={tall ? 22 : 42} width="12" height="12" rx="2" fill="#2A1D1A" />
      <rect x="110" y="60" width="34" height="54" rx="5" fill="#2F4A3A" />
      <rect x="114" y="72" width="26" height="16" rx="2" fill="#FBF5EC" />
      <rect x="148" y={tall ? 50 : 66} width="28" height={tall ? 64 : 48} rx="14" fill="#B3263A" />
      <rect x="152" y={tall ? 64 : 78} width="20" height="10" rx="2" fill="#FBF5EC" />
      {/* basket */}
      <path d="M44 104 h152 l-16 56 h-120 z" fill="#B07A45" />
      <g stroke="#8C5A2E" strokeWidth="3" opacity=".7">
        <path d="M50 118 h140" /><path d="M54 132 h132" /><path d="M58 146 h124" />
        <path d="M80 104 l-6 56" /><path d="M110 104 l-2 56" /><path d="M140 104 l2 56" /><path d="M170 104 l6 56" />
      </g>
      <rect x="40" y="98" width="160" height="12" rx="6" fill="#9A6535" />
      {/* bow */}
      <path d="M120 106 c-18 -16 -34 -6 -26 6 c6 8 20 2 26 -6z" fill="#B3263A" />
      <path d="M120 106 c18 -16 34 -6 26 6 c-6 8 -20 2 -26 -6z" fill="#9E1F31" />
      <path d="M116 108 l-10 22 l8 -2 l4 8 z M124 108 l10 22 l-8 -2 l-4 8 z" fill="#B3263A" />
      <circle cx="120" cy="106" r="5" fill="#7A1F2B" />
    </g>
  );
}

const TINTS: Record<ArtKind, string> = { cake: "#F4E6D4", hamper: "#E9EFE6", basket: "#F6E3E1" };

export function ProductArt({ product, className }: { product: Product; className?: string }) {
  if (product.image) {
    return <img className={className} src={product.image} alt={product.name} />;
  }
  return (
    <svg className={className} viewBox="0 0 240 180" role="img" aria-label={product.name} style={{ background: TINTS[product.art] }}>
      <g opacity=".5" fill="#fff">
        <circle cx="30" cy="30" r="3" /><circle cx="210" cy="24" r="2.5" /><circle cx="196" cy="70" r="2" />
        <circle cx="22" cy="96" r="2" /><circle cx="58" cy="20" r="2" /><circle cx="170" cy="40" r="1.8" />
      </g>
      {product.art === "cake" ? <Cake /> : <Basket tall={product.art === "hamper"} />}
    </svg>
  );
}
