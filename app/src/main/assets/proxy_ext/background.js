let proxyPort = 0;
const port = browser.runtime.connectNative("galaxynavi");
port.onMessage.addListener((msg) => {
  if (msg && typeof msg.port === "number") proxyPort = msg.port;
});
browser.proxy.onRequest.addListener((d) => {
  if (proxyPort > 0 && !d.url.startsWith("http://127.0.0.1")) {
    return { type: "http", host: "127.0.0.1", port: proxyPort };
  }
  return { type: "direct" };
}, { urls: ["<all_urls>"] });
