let proxyPort = 0;
function link() {
  try {
    const p = browser.runtime.connectNative("galaxynavi");
    p.onMessage.addListener((m) => { if (m && typeof m.port === "number") proxyPort = m.port; });
    p.onDisconnect.addListener(() => { setTimeout(link, 1500); });
  } catch (e) { setTimeout(link, 1500); }
}
link();
browser.proxy.onRequest.addListener((d) => {
  if (proxyPort > 0 && !d.url.startsWith("http://127.0.0.1")) {
    return { type: "http", host: "127.0.0.1", port: proxyPort };
  }
  return { type: "direct" };
}, { urls: ["<all_urls>"] });
