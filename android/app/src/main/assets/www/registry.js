// The widget registry: W[type] = { needs: [data kinds], bare?, create(box, ctx) -> { update(kind), destroy() } }.
// On its own so the widget modules can fill it while main.js is still loading.
export const W = {};

// ARC (§4): a widget removed in the ARC fork. Its type stays known so a layout that still names it shows why it is
// empty instead of failing; nothing it used to load (a web page, custom HTML, an internet service) is requested.
export function arcRemoved(title) {
  return {
    needs: [],
    create(box) {
      const d = document.createElement('div');
      d.className = 'empty';
      d.textContent = title + ': removed in the ARC fork';
      box.append(d);
      return { update() {}, destroy() {} };
    },
  };
}
