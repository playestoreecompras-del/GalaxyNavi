let currentProxy = null;

function connectNative() {
  try {
    const port = browser.runtime.connectNative("galaxynavi");
    port.onMessage.addListener((msg) => {
      if (msg && msg.host && msg.port) {
        const isSocks = (msg.protocol === "socks5" || msg.protocol === "socks");
        const info = {
          type: isSocks ? "socks" : "http",
          host: String(msg.host).trim(),
          port: parseInt(msg.port, 10)
        };
        if (isSocks) {
          info.proxyDNS = true;
        }
        currentProxy = info;
      } else {
        currentProxy = null;
      }
    });
    port.onDisconnect.addListener(() => { setTimeout(connectNative, 1500); });
  } catch (e) { setTimeout(connectNative, 1500); }
}
connectNative();

browser.proxy.onRequest.addListener((details) => {
  if (currentProxy && currentProxy.host && currentProxy.port > 0) {
    return currentProxy;
  }
  return { type: "direct" };
}, { urls: ["<all_urls>"] });

browser.proxy.onError.addListener((error) => {
  console.error("Proxy error:", error);
});
