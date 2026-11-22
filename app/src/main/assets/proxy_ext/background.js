let currentProxy = null;

function connectNative() {
  try {
    const port = browser.runtime.connectNative("galaxynavi");
    port.onMessage.addListener((msg) => {
      if (msg && msg.host) {
        currentProxy = {
          type: (msg.protocol === "socks5") ? "socks" : "http",
          host: msg.host,
          port: msg.port,
          proxyDNS: true,
          user: msg.user || "",
          pass: msg.pass || ""
        };
      } else {
        currentProxy = null;
      }
    });
    port.onDisconnect.addListener(() => { setTimeout(connectNative, 1500); });
  } catch (e) { setTimeout(connectNative, 1500); }
}
connectNative();

browser.proxy.onRequest.addListener((details) => {
  if (currentProxy && currentProxy.host) {
    return {
      type: currentProxy.type,
      host: currentProxy.host,
      port: currentProxy.port,
      proxyDNS: true
    };
  }
  return { type: "direct" };
}, { urls: ["<all_urls>"] });

browser.webRequest.onAuthRequired.addListener(
  (details) => {
    if (details.isProxy && currentProxy && currentProxy.user) {
      return { authCredentials: { username: currentProxy.user, password: currentProxy.pass } };
    }
  },
  { urls: ["<all_urls>"] },
  ["blocking"]
);
