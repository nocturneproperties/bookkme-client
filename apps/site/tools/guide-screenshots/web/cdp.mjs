import { writeFileSync } from 'node:fs';
export const sleep = ms => new Promise(r => setTimeout(r, ms));
export const SITE = process.env.SITE_URL ?? 'http://localhost:8080';
export async function connect(port = Number(process.env.CDP_PORT ?? 9333)) {
  const target = await (await fetch(`http://localhost:${port}/json/new?about:blank`, { method: 'PUT' })).json();
  const ws = new WebSocket(target.webSocketDebuggerUrl);
  await new Promise(r => ws.addEventListener('open', r));
  let id = 0; const pending = new Map();
  ws.addEventListener('message', e => { const m = JSON.parse(e.data); if (m.id && pending.has(m.id)) { pending.get(m.id)(m); pending.delete(m.id); } });
  const send = (method, params = {}) => new Promise(r => { const i = ++id; pending.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
  const evaluate = async expr => { const r = await send('Runtime.evaluate', { expression: expr, returnByValue: true, awaitPromise: true }); if (r.result.exceptionDetails) throw new Error(JSON.stringify(r.result.exceptionDetails).slice(0, 400)); return r.result.result.value; };
  await send('Page.enable');
  const page = {
    send, evaluate,
    async open(url, mode, width = 1440, height = 1100) {
      await send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 3, mobile: false });
      await send('Emulation.setEmulatedMedia', { features: [{ name: 'prefers-color-scheme', value: mode }] });
      await send('Page.navigate', { url: SITE + '/' });
      await sleep(1500);
      await evaluate('localStorage.clear()');
      await send('Page.navigate', { url });
      for (let i = 0; i < 40; i++) { await sleep(500); if (await evaluate("!!document.querySelector('.client-demo-frame button')")) break; }
      await sleep(1500);
    },
    async click(selectorOrText, root = ".client-demo-frame") {
      for (let i = 0; i < 20 && !(await evaluate(`!!document.querySelector(${JSON.stringify(root)})`)); i++) await sleep(500);
      const ok = await evaluate(`(() => { const f = document.querySelector(${JSON.stringify(root)}); const t = ${JSON.stringify(selectorOrText)};
        let el = null; try { el = f.querySelector(t); } catch (e) {}
        if (!el) el = [...f.querySelectorAll('button, a, [role=button], [role=tab], label, input')].find(b => b.textContent.trim() === t || b.getAttribute('aria-label') === t);
        if (!el) el = [...f.querySelectorAll('button, a, [role=button], [role=tab], label')].find(b => b.textContent.trim().startsWith(t));
        if (!el) return false; el.click(); return true; })()`);
      if (!ok) throw new Error('not found ' + selectorOrText);
      await sleep(900);
    },
    async shot(path) { const s = await send('Page.captureScreenshot', { format: 'png' }); writeFileSync(path, Buffer.from(s.result.data, 'base64')); },
    async close() { ws.close(); await fetch(`http://localhost:${port}/json/close/${target.id}`); },
  };
  return page;
}
