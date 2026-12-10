// App Natula-ec para Windows: abre a parte do sistema (Caixa, Admin ou Stock) numa janela própria.
const { app, BrowserWindow, shell, Menu } = require('electron');
const pkg = require('./package.json');

const URL_APP = pkg.natulaUrl || 'https://ffaustoforteskk.github.io/Natula-ec/';
const HOST = new URL(URL_APP).host;
let win = null;

if (!app.requestSingleInstanceLock()) app.quit();

function paginaSemLigacao() {
  return 'data:text/html;charset=utf-8,' + encodeURIComponent(
    '<html><body style="font-family:Segoe UI,sans-serif;text-align:center;padding:80px;background:#faf6ef;color:#22141f">' +
    '<h2>Sem ligação à internet</h2><p>Verifique a internet e carregue no botão.</p>' +
    '<button style="font-size:18px;padding:12px 28px;border-radius:10px;border:0;background:#c9962b" ' +
    'onclick="location.href=\'' + URL_APP + '\'">Tentar de novo</button></body></html>');
}

function criarJanela() {
  win = new BrowserWindow({
    width: 1280, height: 820, minWidth: 420, minHeight: 520,
    backgroundColor: '#faf6ef', autoHideMenuBar: true, show: false,
    webPreferences: { contextIsolation: true, sandbox: true }
  });
  win.once('ready-to-show', () => { win.maximize(); win.show(); });
  win.webContents.setUserAgent(win.webContents.getUserAgent() + ' NatulaEcDesktop/' + app.getVersion());
  win.loadURL(URL_APP);

  const externo = (url) => { try { return new URL(url).host !== HOST; } catch (e) { return false; } };
  win.webContents.setWindowOpenHandler(({ url }) => {
    if (externo(url)) shell.openExternal(url);
    return { action: 'deny' };
  });
  win.webContents.on('will-navigate', (e, url) => {
    if (url.startsWith('data:')) return;
    if (externo(url)) { e.preventDefault(); shell.openExternal(url); }
  });
  win.webContents.on('did-fail-load', (e, codigo, desc, url, principal) => {
    if (principal && codigo !== -3) win.loadURL(paginaSemLigacao());
  });
  // F5 / Ctrl+R recarrega; F11 ecrã inteiro; Ctrl+P imprime
  win.webContents.on('before-input-event', (e, i) => {
    if (i.type !== 'keyDown') return;
    if (i.key === 'F5' || (i.control && i.key.toLowerCase() === 'r')) { win.webContents.reload(); e.preventDefault(); }
    if (i.key === 'F11') { win.setFullScreen(!win.isFullScreen()); e.preventDefault(); }
    if (i.control && i.key.toLowerCase() === 'p') { win.webContents.print(); e.preventDefault(); }
  });
}

app.on('second-instance', () => {
  if (win) { if (win.isMinimized()) win.restore(); win.focus(); }
});
app.whenReady().then(() => { Menu.setApplicationMenu(null); criarJanela(); });
app.on('window-all-closed', () => app.quit());
