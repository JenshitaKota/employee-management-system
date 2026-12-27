import { resetDemo } from '../demo/adapter';

export default function DemoBanner() {
  const startOver = () => {
    resetDemo();
    window.location.assign(import.meta.env.BASE_URL);
  };
  return (
    <aside className="demo-banner" aria-label="About this demo">
      <span><strong>Demo.</strong> Sample data that stays in your browser. Try it: sign in as the Manager and approve a leave request.</span>
      <button onClick={startOver}>Start over</button>
    </aside>
  );
}
