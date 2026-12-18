(function () {
    if (!document.getElementById('modalLoginSplit')) {
        const div = document.createElement('div');
        div.innerHTML = `
        <div class="modal-backdrop" id="modalLoginSplit" onclick="if(event.target===this)cerrarLoginSplit()">
            <div class="login-split-card">
                <div class="login-split-left">
                    <div style="display:flex; align-items:center; gap:10px;">
                        <img src="images/logo-bros-chicken.jpg" alt="BROS Chicken">
                        <span style="font:700 20px 'Oswald',sans-serif; letter-spacing:0.04em;">BROS CHICKEN</span>
                    </div>
                    <div>
                        <h2>SABOR A LA BRASA<br>EN CADA SEDE</h2>
                        <p>Accede a tu cuenta para gestionar pedidos, guardar direcciones y disfrutar de nuestras promociones.</p>
                    </div>
                </div>
                <div class="login-split-right" style="max-height:90vh; overflow-y:auto;">
                    <button type="button" class="login-split-close" onclick="cerrarLoginSplit()" title="Cerrar">&times;</button>

                    <!-- VISTA LOGIN -->
                    <div id="vistaSplitLogin">
                        <h2 style="margin:0 0 4px; font:700 28px/1.05 'Oswald',sans-serif; color:var(--red); text-align:center;">BRO'S CHICKEN</h2>
                        <p style="margin:0 0 42px; font-size:13px; color:#666; text-align:center;">Inicia sesi&oacute;n en tu cuenta</p>
                        <div id="alertaLoginSplit" style="margin-bottom:12px;"></div>
                        <form id="formLoginSplit">
                            <div class="login-ico-field" style="margin-bottom:14px;">
                                <svg class="ico-l" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/><polyline points="22,6 12,13 2,6"/></svg>
                                <input type="email" id="splitCorreo" required placeholder="Correo electr&oacute;nico" style="height:42px;">
                            </div>

                            <div class="login-ico-field" style="margin-bottom:14px;">
                                <svg class="ico-l" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                                <input type="password" id="splitClave" required placeholder="Contrase&ntilde;a" style="height:42px;">
                                <button type="button" class="ico-r" id="btnOjoSplit" onclick="toggleClaveSplit()" title="Mostrar / Ocultar">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                                </button>
                            </div>

                            <div style="display:flex; justify-content:space-between; align-items:center; margin:8px 0 24px; font-size:12.5px;">
                                <label style="display:flex; align-items:center; gap:6px; color:#555; cursor:pointer;">
                                    <input type="checkbox" id="splitRecordar" checked style="accent-color:var(--red);">
                                    <span>Recordarme</span>
                                </label>
                                <a href="javascript:void(0)" onclick="mostrarRecuperarSplit()" style="color:var(--red); font-weight:700; text-decoration:none;">&iquest;Olvidaste tu contrase&ntilde;a?</a>
                            </div>

                            <button type="submit" class="btn btn-primary" style="width:100%; height:42px; font:700 14px 'Oswald',sans-serif; letter-spacing:0.06em;">INICIAR SESI&Oacute;N &rarr;</button>

                            <div style="display:flex; align-items:center; gap:10px; margin:14px 0; color:#999; font-size:12px;">
                                <span style="flex:1; height:1px; background:#eaeaea;"></span>
                                <span>o</span>
                                <span style="flex:1; height:1px; background:#eaeaea;"></span>
                            </div>

                            <button type="button" class="btn btn-outline" onclick="cambiarVistaAuth('registro')" style="width:100%; height:42px; font-weight:700; font-size:13px;">Crear cuenta de cliente</button>
                        </form>
                    </div>

                    <!-- VISTA REGISTRO (NUEVO CLIENTE) -->
                    <div id="vistaSplitRegistro" style="display:none;">
                        <small style="display:block; font-size:10px; font-weight:700; letter-spacing:0.12em; color:var(--red);">NUEVO CLIENTE</small>
                        <h2 style="margin:2px 0 4px; font:700 26px/1.05 'Oswald',sans-serif; color:#111;">CREA TU CUENTA</h2>
                        <p style="margin:0 0 14px; font-size:12px; color:#666;">Reg&iacute;strate para guardar direcciones y realizar pedidos.</p>
                        <div id="alertaRegSplit" style="margin-bottom:10px;"></div>
                        <form id="formRegSplit" style="display:grid; gap:10px;">
                            <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px;">
                                <div class="campo"><label style="font-size:11px;">Nombres</label><input type="text" id="regNombres" required placeholder="Tus nombres" style="height:36px;"></div>
                                <div class="campo"><label style="font-size:11px;">Apellidos</label><input type="text" id="regApellidos" required placeholder="Tus apellidos" style="height:36px;"></div>
                            </div>
                            <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px;">
                                <div class="campo"><label style="font-size:11px;">DNI</label><input type="text" id="regDni" maxlength="8" inputmode="numeric" required placeholder="8 d&iacute;gitos" oninput="this.value=this.value.replace(/\\D/g,'')" style="height:36px;"></div>
                                <div class="campo"><label style="font-size:11px;">Tel&eacute;fono</label><input type="tel" id="regTel" maxlength="9" inputmode="numeric" required placeholder="999 999 999" oninput="this.value=this.value.replace(/\\D/g,'')" style="height:36px;"></div>
                            </div>
                            <div class="campo">
                                <label style="font-size:11px;">Correo electr&oacute;nico</label>
                                <div class="login-ico-field" style="margin-bottom:0;">
                                    <svg class="ico-l" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/><polyline points="22,6 12,13 2,6"/></svg>
                                    <input type="email" id="regCorreo" required placeholder="correo@ejemplo.com" style="height:36px;">
                                </div>
                            </div>
                            <div class="campo">
                                <label style="font-size:11px;">Contrase&ntilde;a</label>
                                <div class="login-ico-field" style="margin-bottom:0;">
                                    <svg class="ico-l" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                                    <input type="password" id="regClave" minlength="6" required placeholder="&bull;&bull;&bull;&bull;&bull;&bull;&bull;&bull;" style="height:36px;">
                                    <button type="button" class="ico-r" id="btnOjoReg1" onclick="toggleClaveCampo('regClave','btnOjoReg1')" title="Mostrar / Ocultar">
                                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                                    </button>
                                </div>
                            </div>
                            <div class="campo">
                                <label style="font-size:11px;">Confirmar contrase&ntilde;a</label>
                                <div class="login-ico-field" style="margin-bottom:0;">
                                    <svg class="ico-l" width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="11" width="18" height="11" rx="2" ry="2"/><path d="M7 11V7a5 5 0 0 1 10 0v4"/></svg>
                                    <input type="password" id="regClave2" minlength="6" required placeholder="&bull;&bull;&bull;&bull;&bull;&bull;&bull;&bull;" style="height:36px;">
                                    <button type="button" class="ico-r" id="btnOjoReg2" onclick="toggleClaveCampo('regClave2','btnOjoReg2')" title="Mostrar / Ocultar">
                                        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>
                                    </button>
                                </div>
                            </div>

                            <button type="submit" class="btn btn-primary" style="width:100%; height:40px; font:700 14px 'Oswald',sans-serif; letter-spacing:0.06em; margin-top:4px;">CREAR CUENTA &rarr;</button>

                            <div style="display:flex; align-items:center; gap:10px; margin:4px 0; color:#999; font-size:12px;">
                                <span style="flex:1; height:1px; background:#eaeaea;"></span>
                                <span>o</span>
                                <span style="flex:1; height:1px; background:#eaeaea;"></span>
                            </div>

                            <button type="button" class="btn btn-outline" onclick="cambiarVistaAuth('login')" style="width:100%; height:38px; font-weight:700; font-size:12.5px;">Ya tengo una cuenta</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>`;
        document.body.appendChild(div.firstElementChild);

        const correoGuardado = localStorage.getItem('correoRecordadoBros');
        if (correoGuardado) document.getElementById('splitCorreo').value = correoGuardado;

        window.toggleClaveCampo = function (inpId, btnId) {
            const inp = document.getElementById(inpId);
            const btn = document.getElementById(btnId);
            if (!inp) return;
            const mostrar = inp.type === 'password';
            inp.type = mostrar ? 'text' : 'password';
            if (btn) {
                btn.style.color = '#666';
                btn.innerHTML = mostrar
                    ? '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>'
                    : '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>';
            }
        };
        window.toggleClaveSplit = function () {
            window.toggleClaveCampo('splitClave', 'btnOjoSplit');
        };
        window.cambiarVistaAuth = function (vista) {
            document.getElementById('alertaLoginSplit').innerHTML = '';
            document.getElementById('alertaRegSplit').innerHTML = '';
            document.getElementById('vistaSplitLogin').style.display = vista === 'login' ? '' : 'none';
            document.getElementById('vistaSplitRegistro').style.display = vista === 'registro' ? '' : 'none';
        };
        window.mostrarRecuperarSplit = function () {
            document.getElementById('alertaLoginSplit').innerHTML = `<div class="alerta-ok" style="margin-bottom:0;">Para restablecer tu contrase&ntilde;a comun&iacute;cate con administraci&oacute;n o usa tu correo registrado.</div>`;
        };
        window.abrirLoginSplit = function (msg) {
            window.cambiarVistaAuth('login');
            const al = document.getElementById('alertaLoginSplit');
            al.innerHTML = msg ? `<div class="alerta-error" style="margin-bottom:0;">${msg}</div>` : '';
            document.getElementById('modalLoginSplit').classList.add('open');
        };
        window.cerrarLoginSplit = function () {
            document.getElementById('modalLoginSplit').classList.remove('open');
        };
        window.abrirLogin = window.abrirLoginSplit;
        window.cerrarLogin = window.cerrarLoginSplit;

        document.getElementById('formLoginSplit').addEventListener('submit', async e => {
            e.preventDefault();
            const al = document.getElementById('alertaLoginSplit');
            al.innerHTML = '';
            const correoVal = document.getElementById('splitCorreo').value.trim();
            if (document.getElementById('splitRecordar').checked) {
                localStorage.setItem('correoRecordadoBros', correoVal);
            } else {
                localStorage.removeItem('correoRecordadoBros');
            }
            const res = await fetch('/api/sesion/login', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({
                    usuario: correoVal,
                    clave: document.getElementById('splitClave').value
                })
            });
            const data = await res.json();
            if (!res.ok) {
                al.innerHTML = `<div class="alerta-error" style="margin-bottom:0;">${data.error || 'Credenciales incorrectas.'}</div>`;
                return;
            }
            const redir = sessionStorage.getItem('postLoginRedirect');
            if (redir && data.rol === 'CLIENTE') {
                sessionStorage.removeItem('postLoginRedirect');
                window.location.href = redir;
                return;
            }
            window.location.href = data.destino || 'index.html';
        });

        document.getElementById('formRegSplit').addEventListener('submit', async e => {
            e.preventDefault();
            const al = document.getElementById('alertaRegSplit');
            al.innerHTML = '';
            const res = await fetch('/api/sesion/registro', {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({
                    dni: document.getElementById('regDni').value.trim(),
                    telefono: document.getElementById('regTel').value.trim(),
                    nombres: document.getElementById('regNombres').value.trim(),
                    apellidos: document.getElementById('regApellidos').value.trim(),
                    correo: document.getElementById('regCorreo').value.trim(),
                    clave: document.getElementById('regClave').value,
                    confirmarClave: document.getElementById('regClave2').value
                })
            });
            const data = await res.json();
            if (!res.ok) {
                al.innerHTML = `<div class="alerta-error" style="margin-bottom:0;">${data.error || 'No se pudo crear la cuenta.'}</div>`;
                return;
            }
            const redir = sessionStorage.getItem('postLoginRedirect');
            if (redir) {
                sessionStorage.removeItem('postLoginRedirect');
                window.location.href = redir;
                return;
            }
            window.location.reload();
        });
    }

    if (!document.getElementById('modalLogin')) {
        const div = document.createElement('div');
        div.innerHTML = `
        <div class="modal-backdrop" id="modalLogin" onclick="if(event.target===this)cerrarLogin()">
            <div class="modal-card">
                <div class="modal-head"><h3>Iniciar sesi&oacute;n</h3><button type="button" class="modal-close" onclick="cerrarLogin()">&times;</button></div>
                <form id="formLogin">
                    <div class="modal-body" style="display:grid; gap:14px;">
                        <div id="alertaLogin"></div>
                        <div class="campo"><label>Correo</label><input type="email" id="loginUsuario" required placeholder="Ej: admin@brasas.pe"></div>
                        <div class="campo"><label>Contrase&ntilde;a</label><input type="password" id="loginClave" required placeholder="••••••••"></div>
                        <div class="campo" id="wrapLoginSede" style="display:none;"><label>Sede asignada</label><select id="loginSede"></select></div>
                        <div style="background:#f7f7f7; padding:10px 12px; border-radius:8px; font-size:12px; color:#555; line-height:1.5;">
                            <b>Accesos de prueba:</b><br>
                            <a href="javascript:void(0)" onclick="rellenarLogin('gerente@brasas.pe','gerente123',true)" style="color:#E50914; font-weight:600;">Gerente</a> (gerente@brasas.pe / gerente123)<br>
                            <a href="javascript:void(0)" onclick="rellenarLogin('repartidor@brasas.pe','repartidor123',true)" style="color:#E50914; font-weight:600;">Repartidor</a> (repartidor@brasas.pe / repartidor123)<br>
                            <a href="javascript:void(0)" onclick="rellenarLogin('cliente@brasas.pe','cliente123',false)" style="color:#E50914; font-weight:600;">Cliente</a> (cliente@brasas.pe / cliente123)
                        </div>
                    </div>
                    <div class="modal-foot"><button type="button" class="btn btn-outline" onclick="cerrarLogin()">Cancelar</button><button type="submit" class="btn btn-primary">Ingresar</button></div>
                </form>
            </div>
        </div>`;
        document.body.appendChild(div.firstElementChild);

        const form = document.getElementById('formLogin');
        if (form) {
            form.addEventListener('submit', async function (e) {
                e.preventDefault();
                const res = await fetch('/api/sesion/login', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({
                        usuario: document.getElementById('loginUsuario').value.trim(),
                        clave: document.getElementById('loginClave').value,
                        idSede: Number(document.getElementById('loginSede').value || 1)
                    })
                });
                const data = await res.json();
                if (!res.ok) {
                    document.getElementById('alertaLogin').innerHTML = `<div class="alerta-error">${data.error}</div>`;
                    return;
                }
                const nextUrl = sessionStorage.getItem('postLoginRedirect');
                if (nextUrl && data.rol === 'CLIENTE') {
                    sessionStorage.removeItem('postLoginRedirect');
                    window.location.href = nextUrl;
                    return;
                }
                window.location.href = data.destino || 'index.html';
            });
        }
    }

    if (!document.getElementById('drawerPedido')) {
        const cDiv = document.createElement('div');
        cDiv.innerHTML = `
        <div class="drawer-backdrop" id="drawerPedido" onclick="if(event.target===this)cerrarCarrito()">
            <aside class="pedido-drawer">
                <div class="drawer-head">
                    <h2>TU PEDIDO</h2>
                    <div style="display:flex; align-items:center; gap:10px;">
                        <span id="drawerCount" style="font-size:12px; color:#777;">0 productos</span>
                        <button type="button" class="modal-close" onclick="cerrarCarrito()">&times;</button>
                    </div>
                </div>
                <div class="delivery-toggle">
                    <button type="button" class="delivery-opt active" id="btnModoDelivery" onclick="setModoEntrega('DELIVERY')">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="1" y="3" width="15" height="13"/><polygon points="16 8 20 8 23 11 23 16 16 16 16 8"/><circle cx="5.5" cy="18.5" r="2.5"/><circle cx="18.5" cy="18.5" r="2.5"/></svg>
                        Delivery
                    </button>
                    <button type="button" class="delivery-opt" id="btnModoRecojo" onclick="setModoEntrega('RECOJO')">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 0 1-8 0"/></svg>
                        Recojo
                    </button>
                </div>
                <div class="drawer-addr">
                    <div style="display:flex; align-items:center; gap:8px;">
                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#E50914" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
                        <span id="drawerSedeDir">Sede seleccionada</span>
                    </div>
                    <span style="color:#888;">&rsaquo;</span>
                </div>
                <div class="drawer-items" id="carritoLista"></div>
                <div class="drawer-summary">
                    <div class="drawer-summary-row"><span>Subtotal</span><b id="drawerSubtotal" style="color:#222;">S/ 0.00</b></div>
                    <div class="drawer-summary-row"><span>Delivery</span><b id="drawerDelivery" style="color:#222;">S/ 5.00</b></div>
                    <div class="drawer-total-row">
                        <span style="font-size:14px; font-weight:600; color:#222;">Total</span>
                        <strong id="carritoTotal">S/ 0.00</strong>
                    </div>
                    <button type="button" class="btn btn-primary" onclick="window.location.href='carrito.html'" style="width:100%; height:46px; font-size:14px; margin-top:10px;">Ver carrito &rarr;</button>
                    <div style="text-align:center; font-size:11px; color:#888; margin-top:6px; display:flex; align-items:center; justify-content:center; gap:6px;">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="1" y="4" width="22" height="16" rx="2" ry="2"/><line x1="1" y1="10" x2="23" y2="10"/></svg>
                        Pago seguro con Yape, Plin o tarjeta
                    </div>
                </div>
            </aside>
        </div>`;
        document.body.appendChild(cDiv.firstElementChild);
    }

    let modoEntrega = localStorage.getItem('modoEntregaBros') || 'DELIVERY';
    let sedesCache = [];

    window.setModoEntrega = function (m) {
        modoEntrega = m;
        localStorage.setItem('modoEntregaBros', m);
        document.getElementById('btnModoDelivery').classList.toggle('active', m === 'DELIVERY');
        document.getElementById('btnModoRecojo').classList.toggle('active', m === 'RECOJO');
        window.renderCarritoModal();
    };

    window.obtenerCarrito = function () {
        try { return JSON.parse(localStorage.getItem('carritoBros') || '[]'); } catch (e) { return []; }
    };
    window.guardarCarrito = function (items) {
        localStorage.setItem('carritoBros', JSON.stringify(items));
        window.actualizarBotonCarrito();
    };
    window.agregarAlCarrito = function (item) {
        const items = window.obtenerCarrito();
        const key = `${item.nombre}|${(item.cremas || []).join(',')}|${item.bebida || ''}`;
        const existing = items.find(x => `${x.nombre}|${(x.cremas || []).join(',')}|${x.bebida || ''}` === key);
        if (existing) {
            existing.cantidad = (existing.cantidad || 1) + 1;
        } else {
            item.cantidad = 1;
            items.push(item);
        }
        window.guardarCarrito(items);
    };
    window.cambiarCantidadCarrito = function (idx, delta) {
        const items = window.obtenerCarrito();
        if (!items[idx]) return;
        items[idx].cantidad = (items[idx].cantidad || 1) + delta;
        if (items[idx].cantidad <= 0) items.splice(idx, 1);
        window.guardarCarrito(items);
        window.renderCarritoModal();
    };
    window.quitarDelCarrito = function (idx) {
        const items = window.obtenerCarrito();
        items.splice(idx, 1);
        window.guardarCarrito(items);
        window.renderCarritoModal();
    };
    window.renderCarritoModal = function () {
        const items = window.obtenerCarrito();
        const totalUnids = items.reduce((a, b) => a + (b.cantidad || 1), 0);
        document.getElementById('drawerCount').textContent = `${totalUnids} ${totalUnids === 1 ? 'producto' : 'productos'}`;

        const idSede = localStorage.getItem('sedeSeleccionada');
        const sedeObj = sedesCache.find(s => String(s.idSede) === String(idSede));
        document.getElementById('drawerSedeDir').textContent = sedeObj ? `${sedeObj.ubicacion || sedeObj.nombre}` : 'Sede por confirmar';

        const box = document.getElementById('carritoLista');
        if (!items.length) {
            box.innerHTML = `<p style="margin:20px 0; color:#777; font-size:13px; text-align:center;">A&uacute;n no agregaste productos a tu pedido.</p>`;
            document.getElementById('drawerSubtotal').textContent = 'S/ 0.00';
            document.getElementById('drawerDelivery').textContent = modoEntrega === 'DELIVERY' ? 'S/ 5.00' : 'S/ 0.00';
            document.getElementById('carritoTotal').textContent = 'S/ 0.00';
            return;
        }
        let subtotal = 0;
        box.innerHTML = items.map((it, i) => {
            const cant = it.cantidad || 1;
            subtotal += Number(it.precio || 0) * cant;
            return `<div class="drawer-item" style="grid-template-columns: 62px 1fr auto; align-items:center;">
                <img src="${it.imagen || 'images/chicken.jpg'}" alt="${it.nombre}" onclick="verDetalleItemCarrito(${i})" style="cursor:pointer;" onerror="this.src='images/chicken.jpg'">
                <div style="min-width:0; cursor:pointer;" onclick="verDetalleItemCarrito(${i})">
                    <b style="font-size:13px; display:block;">${it.nombre}</b>
                    <div style="color:var(--red); font-weight:700; font-size:13px; margin-top:2px;">S/ ${Number(it.precio || 0).toFixed(2)}</div>
                    <div class="qty-stepper" onclick="event.stopPropagation()">
                        <button type="button" class="qty-btn" onclick="cambiarCantidadCarrito(${i}, -1)">-</button>
                        <span style="font-weight:700; min-width:16px; text-align:center;">${cant}</span>
                        <button type="button" class="qty-btn" onclick="cambiarCantidadCarrito(${i}, 1)">+</button>
                    </div>
                </div>
                <button type="button" class="modal-close" onclick="quitarDelCarrito(${i})" title="Eliminar producto" style="width:36px; height:36px; color:var(--red); align-self:center;">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6"/><path d="M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/></svg>
                </button>
            </div>`;
        }).join('');
        const delivery = modoEntrega === 'DELIVERY' ? 5.00 : 0.00;
        document.getElementById('drawerSubtotal').textContent = `S/ ${subtotal.toFixed(2)}`;
        document.getElementById('drawerDelivery').textContent = `S/ ${delivery.toFixed(2)}`;
        document.getElementById('carritoTotal').textContent = `S/ ${(subtotal + delivery).toFixed(2)}`;
    };
    if (!document.getElementById('modalDetalleCarrito')) {
        const dc = document.createElement('div');
        dc.innerHTML = `
        <div class="modal-backdrop" id="modalDetalleCarrito" style="z-index:1300;" onclick="if(event.target===this)cerrarDetalleCarrito()">
            <div class="modal-card modal-detail-card">
                <button type="button" class="modal-close detail-close-btn" onclick="cerrarDetalleCarrito()">&times;</button>
                <div class="detail-split">
                    <div class="detail-photo"><img id="dcImg" src="images/chicken.jpg" alt="Producto" onerror="this.src='images/chicken.jpg'"></div>
                    <div class="detail-info">
                        <span class="kicker" id="dcCat">EN TU PEDIDO</span>
                        <h2 id="dcNombre">Producto</h2>
                        <p id="dcDesc" class="detail-desc"></p>
                        <div style="margin-bottom:16px;"><span class="detail-status-pill">&#9679; En tu pedido</span></div>
                        <hr class="detail-divider">
                        <div style="margin-bottom:16px;">
                            <label class="detail-label">Elige tus cremas</label>
                            <div class="crema-pills" id="dcCremas">
                                <label class="crema-pill"><input type="checkbox" value="Mayonesa" onchange="this.closest('.crema-pill').classList.toggle('selected',this.checked)"><span>Mayonesa</span></label>
                                <label class="crema-pill"><input type="checkbox" value="Aji pollero" onchange="this.closest('.crema-pill').classList.toggle('selected',this.checked)"><span>Aj&iacute; pollero</span></label>
                                <label class="crema-pill"><input type="checkbox" value="Vinagreta" onchange="this.closest('.crema-pill').classList.toggle('selected',this.checked)"><span>Vinagreta</span></label>
                                <label class="crema-pill"><input type="checkbox" value="Tartara" onchange="this.closest('.crema-pill').classList.toggle('selected',this.checked)"><span>T&aacute;rtara</span></label>
                                <label class="crema-pill"><input type="checkbox" value="Ketchup" onchange="this.closest('.crema-pill').classList.toggle('selected',this.checked)"><span>K&eacute;tchup</span></label>
                                <label class="crema-pill"><input type="checkbox" value="Mostaza" onchange="this.closest('.crema-pill').classList.toggle('selected',this.checked)"><span>Mostaza</span></label>
                            </div>
                        </div>
                        <div class="campo" style="margin-bottom:18px;">
                            <label class="detail-label">Bebida acompa&ntilde;ante</label>
                            <select id="dcBebida" onchange="actualizarPrecioDetalleCarrito()"></select>
                        </div>
                        <div class="price-wrap" style="margin-bottom:16px;">
                            <span class="price-now" id="dcPrecio" style="font-size:28px; color:var(--red);">S/ 0.00</span>
                        </div>
                        <button type="button" class="btn btn-primary" onclick="guardarDetalleCarrito()" style="height:44px; padding:0 22px; font-size:14px;">Guardar cambios</button>
                    </div>
                </div>
            </div>
        </div>`;
        document.body.appendChild(dc.firstElementChild);
    }

    let editIdxCarrito = -1;
    let editPrecioBase = 0;

    window.actualizarPrecioDetalleCarrito = function () {
        const sel = document.getElementById('dcBebida');
        const extra = Number(sel.options[sel.selectedIndex]?.dataset?.precio || 0);
        document.getElementById('dcPrecio').textContent = `S/ ${(editPrecioBase + extra).toFixed(2)}`;
    };

    window.verDetalleItemCarrito = async function (idx) {
        const items = window.obtenerCarrito();
        const it = items[idx];
        if (!it) return;
        editIdxCarrito = idx;
        document.getElementById('dcImg').src = it.imagen || 'images/chicken.jpg';
        document.getElementById('dcCat').textContent = (it.categoria || 'EN TU PEDIDO').toUpperCase();
        document.getElementById('dcNombre').textContent = (it.nombre || '').toUpperCase();
        document.getElementById('dcDesc').textContent = it.descripcion || 'Preparado al momento con nuestras cremas y acompanamientos.';

        const catLow = (it.categoria || '').toLowerCase();
        const esBebida = catLow.includes('bebida') || catLow.includes('gaseosa');
        document.getElementById('dcCremas').parentElement.style.display = esBebida ? 'none' : '';
        document.getElementById('dcBebida').parentElement.style.display = esBebida ? 'none' : '';

        const seleccionadas = it.cremas || [];
        document.querySelectorAll('#dcCremas input').forEach(cb => {
            cb.checked = seleccionadas.includes(cb.value);
            cb.closest('.crema-pill').classList.toggle('selected', cb.checked);
        });

        const idSede = localStorage.getItem('sedeSeleccionada') || 1;
        let bebidas = [];
        try {
            const prods = await fetch(`/api/productos?idSede=${idSede}`).then(r => r.json());
            bebidas = prods.filter(x => ((x.nombreCategoria || '').toLowerCase().includes('bebida') || (x.nombreCategoria || '').toLowerCase().includes('gaseosa')) && Number(x.stockActual) > 0 && x.nombre !== it.nombre);
        } catch (e) {}

        const selBeb = document.getElementById('dcBebida');
        selBeb.innerHTML = `<option value="Sin bebida adicional" data-precio="0">Sin bebida adicional</option>` +
            bebidas.map(b => `<option value="${b.nombre}" data-precio="${Number(b.precioFinal)}">${b.nombre} + S/ ${Number(b.precioFinal).toFixed(2)}</option>`).join('');
        selBeb.value = it.bebida || 'Sin bebida adicional';

        const extraActual = Number(selBeb.options[selBeb.selectedIndex]?.dataset?.precio || 0);
        editPrecioBase = it.precioBase != null ? Number(it.precioBase) : Math.max(0, Number(it.precio || 0) - extraActual);

        window.actualizarPrecioDetalleCarrito();
        document.getElementById('modalDetalleCarrito').classList.add('open');
    };

    window.guardarDetalleCarrito = function () {
        if (editIdxCarrito < 0) return;
        const items = window.obtenerCarrito();
        const it = items[editIdxCarrito];
        if (!it) return;
        const cremas = Array.from(document.querySelectorAll('#dcCremas input:checked')).map(cb => cb.value);
        const selBeb = document.getElementById('dcBebida');
        const bebida = selBeb.value;
        const extra = Number(selBeb.options[selBeb.selectedIndex]?.dataset?.precio || 0);
        it.cremas = cremas;
        it.bebida = bebida;
        it.precioBase = editPrecioBase;
        it.precio = Number((editPrecioBase + extra).toFixed(2));
        window.guardarCarrito(items);
        window.renderCarritoModal();
        if (typeof window.renderPaginaCarrito === 'function') window.renderPaginaCarrito();
        window.cerrarDetalleCarrito();
    };

    window.cerrarDetalleCarrito = function () {
        document.getElementById('modalDetalleCarrito').classList.remove('open');
    };

    window.abrirCarrito = function () {
        document.getElementById('btnModoDelivery').classList.toggle('active', modoEntrega === 'DELIVERY');
        document.getElementById('btnModoRecojo').classList.toggle('active', modoEntrega === 'RECOJO');
        window.renderCarritoModal();
        document.getElementById('drawerPedido').classList.add('open');
    };
    window.cerrarCarrito = function () {
        document.getElementById('drawerPedido').classList.remove('open');
    };

    window.actualizarBotonCarrito = function () {
        const btn = document.getElementById('btnPedidoHeader');
        if (!btn) return;
        const items = window.obtenerCarrito();
        const totalUnids = items.reduce((a, b) => a + (b.cantidad || 1), 0);
        if (totalUnids > 0) {
            btn.className = 'btn btn-outline btn-sm';
            btn.href = 'javascript:void(0)';
            btn.onclick = function (e) { e.preventDefault(); window.abrirCarrito(); };
            btn.innerHTML = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 0 1-8 0"/></svg> Mi pedido <span class="cart-badge">${totalUnids}</span>`;
        } else {
            btn.className = 'btn btn-primary btn-sm';
            btn.href = 'menu.html';
            btn.onclick = null;
            btn.innerHTML = `<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 0 1-8 0"/></svg> Mi pedido`;
        }
    };

    if (!window.abrirLogin) {
        window.abrirLogin = function () {
            window.location.href = 'login.html';
        };
        window.cerrarLogin = function () { document.getElementById('modalLogin').classList.remove('open'); };
        window.rellenarLogin = function (u, c, s) {
            document.getElementById('loginUsuario').value = u;
            document.getElementById('loginClave').value = c;
            document.getElementById('wrapLoginSede').style.display = s ? '' : 'none';
        };
    }

    const loginUser = document.getElementById('loginUsuario');
    if (loginUser) {
        loginUser.addEventListener('input', e => {
            const v = e.target.value.trim().toLowerCase();
            const requiereSede = v.includes('gerente') || v.includes('repartidor');
            document.getElementById('wrapLoginSede').style.display = requiereSede ? '' : 'none';
        });
    }

    fetch('/api/sedes').then(r => r.json()).then(sedes => {
        sedesCache = sedes;
        const sel = document.getElementById('selectSede');
        if (sel && !sel.dataset.handled) {
            sel.innerHTML = `<option value="">Sede: Sin identificar</option>` +
                sedes.map(s => `<option value="${s.idSede}">Sede: ${s.nombre}</option>`).join('');
            const saved = localStorage.getItem('sedeSeleccionada');
            sel.value = saved || '';
            sel.addEventListener('change', () => {
                if (sel.value) localStorage.setItem('sedeSeleccionada', sel.value);
                else localStorage.removeItem('sedeSeleccionada');
            });
        }
        const loginSel = document.getElementById('loginSede');
        if (loginSel && !loginSel.options.length) {
            loginSel.innerHTML = sedes.map(s => `<option value="${s.idSede}">${s.nombre}</option>`).join('');
        }
    });

    if (!document.getElementById('drawerNotif')) {
        const nDiv = document.createElement('div');
        nDiv.innerHTML = `
        <div class="drawer-backdrop" id="drawerNotif" onclick="if(event.target===this)cerrarNotificaciones()">
            <aside class="pedido-drawer">
                <div class="drawer-head">
                    <h2>NOTIFICACIONES</h2>
                    <div style="display:flex; align-items:center; gap:10px;">
                        <button type="button" class="btn btn-outline btn-sm" onclick="marcarTodasLeidas()">Marcar le&iacute;das</button>
                        <button type="button" class="modal-close" onclick="cerrarNotificaciones()">&times;</button>
                    </div>
                </div>
                <div class="drawer-items" id="notifLista"></div>
            </aside>
        </div>`;
        document.body.appendChild(nDiv.firstElementChild);
    }

    window.obtenerNotificaciones = function () {
        let base = JSON.parse(localStorage.getItem('notifBros') || 'null');
        if (!base) {
            base = [
                { id: 1, titulo: 'Promocion vigente', texto: 'Aprovecha Martes de Mostrito con 10% de descuento hoy.', fecha: 'Hoy', leida: false },
                { id: 2, titulo: 'Bienvenido a BROS Chicken', texto: 'Ya puedes hacer tus pedidos para delivery o recojo en nuestras 3 sedes.', fecha: 'Hoy', leida: false }
            ];
            localStorage.setItem('notifBros', JSON.stringify(base));
        }
        const pedidos = JSON.parse(localStorage.getItem('historialPedidosBros') || '[]');
        const leidasPedidos = JSON.parse(localStorage.getItem('notifPedidosLeidas') || '[]');
        const dePedidos = pedidos.slice(0, 5).map(p => ({
            id: 'ped-' + p.codigo,
            titulo: `Pedido ${p.codigo} confirmado`,
            texto: `${p.sede} · ${p.modalidad} · S/ ${Number(p.total).toFixed(2)}`,
            fecha: p.fecha || 'Reciente',
            leida: leidasPedidos.includes('ped-' + p.codigo)
        }));
        return [...dePedidos, ...base];
    };

    window.renderNotificaciones = function () {
        const lista = window.obtenerNotificaciones();
        const noLeidas = lista.filter(n => !n.leida).length;
        const badgeAvatar = document.getElementById('avatarNotifBadge');
        const badgeMenu = document.getElementById('menuNotifBadge');
        if (badgeAvatar) {
            badgeAvatar.textContent = noLeidas;
            badgeAvatar.style.display = noLeidas > 0 ? 'inline-flex' : 'none';
        }
        if (badgeMenu) {
            badgeMenu.textContent = noLeidas;
            badgeMenu.style.display = noLeidas > 0 ? 'inline-flex' : 'none';
        }
        const box = document.getElementById('notifLista');
        if (!box) return;
        box.innerHTML = lista.length ? lista.map(n => `
            <div onclick="marcarNotifLeida('${n.id}')" style="padding:14px; border:1px solid ${n.leida ? '#eeeeee' : '#fecaca'}; background:${n.leida ? '#ffffff' : '#fffafa'}; border-radius:10px; cursor:pointer;">
                <div style="display:flex; justify-content:space-between; align-items:center; gap:8px;">
                    <b style="font-size:13px;">${n.titulo}</b>
                    ${n.leida ? '' : '<span style="width:8px; height:8px; border-radius:50%; background:var(--red); flex-shrink:0;"></span>'}
                </div>
                <p style="margin:4px 0 6px; font-size:12px; color:#555; line-height:1.45;">${n.texto}</p>
                <small style="font-size:11px; color:#888;">${n.fecha}</small>
            </div>`).join('') : `<p style="color:#777; font-size:13px; text-align:center;">No tienes notificaciones.</p>`;
    };

    window.marcarNotifLeida = function (id) {
        if (String(id).startsWith('ped-')) {
            const lp = JSON.parse(localStorage.getItem('notifPedidosLeidas') || '[]');
            if (!lp.includes(id)) { lp.push(id); localStorage.setItem('notifPedidosLeidas', JSON.stringify(lp)); }
        } else {
            const base = JSON.parse(localStorage.getItem('notifBros') || '[]');
            base.forEach(n => { if (String(n.id) === String(id)) n.leida = true; });
            localStorage.setItem('notifBros', JSON.stringify(base));
        }
        window.renderNotificaciones();
    };

    window.marcarTodasLeidas = function () {
        const base = JSON.parse(localStorage.getItem('notifBros') || '[]');
        base.forEach(n => n.leida = true);
        localStorage.setItem('notifBros', JSON.stringify(base));
        const pedidos = JSON.parse(localStorage.getItem('historialPedidosBros') || '[]');
        localStorage.setItem('notifPedidosLeidas', JSON.stringify(pedidos.map(p => 'ped-' + p.codigo)));
        window.renderNotificaciones();
    };

    window.abrirNotificaciones = function () {
        const dd = document.getElementById('avatarDropdown');
        if (dd) dd.classList.remove('open');
        window.renderNotificaciones();
        document.getElementById('drawerNotif').classList.add('open');
    };

    window.cerrarNotificaciones = function () {
        document.getElementById('drawerNotif').classList.remove('open');
    };

    window.toggleAvatarMenu = function (e) {
        e.stopPropagation();
        const dd = document.getElementById('avatarDropdown');
        if (dd) dd.classList.toggle('open');
    };
    document.addEventListener('click', () => {
        const dd = document.getElementById('avatarDropdown');
        if (dd) dd.classList.remove('open');
    });

    window.renderHeaderSesion = async function () {
        try {
            const s = await fetch('/api/sesion/actual').then(r => r.json());
            const box = document.getElementById('headerActions');
            if (!box) return;
            if (s.autenticado && s.rol === 'GERENTE') {
                box.innerHTML = `<a href="inventario.html" class="btn btn-outline btn-sm">Mi Inventario</a><button type="button" class="btn btn-primary btn-sm" onclick="fetch('/api/sesion/logout',{method:'POST'}).then(()=>location.reload())">Cerrar sesi&oacute;n</button>`;
            } else if (s.autenticado && s.rol === 'CLIENTE') {
                const ini = (s.nombre || 'CL').trim().slice(0, 2).toUpperCase();
                box.innerHTML = `
                    <div class="avatar-menu-wrap">
                        <button type="button" class="avatar-circle-btn" onclick="toggleAvatarMenu(event)" title="${s.nombre || 'Cliente'}" style="position:relative;">
                            ${ini}
                            <span id="avatarNotifBadge" class="cart-badge" style="position:absolute; top:-5px; right:-6px; border:2px solid #111; display:none;">0</span>
                        </button>
                        <div class="avatar-dropdown" id="avatarDropdown" style="min-width:210px;">
                            <a href="cliente.html" style="padding:8px 10px; font-size:13px; font-weight:600; color:#222; display:flex; align-items:center; gap:8px; border-radius:6px;">
                                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                                Ver mi perfil
                            </a>
                            <button type="button" onclick="abrirNotificaciones()" style="color:#222; display:flex; align-items:center; justify-content:space-between; width:100%;">
                                <span style="display:flex; align-items:center; gap:8px;">
                                    <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.73 21a2 2 0 0 1-3.46 0"/></svg>
                                    Notificaciones
                                </span>
                                <span id="menuNotifBadge" class="cart-badge" style="display:none;">0</span>
                            </button>
                            <div style="border-top:1px solid #eee; margin:4px 0;"></div>
                            <button type="button" onclick="fetch('/api/sesion/logout',{method:'POST'}).then(()=>location.reload())">Cerrar sesi&oacute;n</button>
                        </div>
                    </div>
                    <a href="menu.html" id="btnPedidoHeader" class="btn btn-primary btn-sm" style="gap:6px;">Mi pedido</a>`;
                window.actualizarBotonCarrito();
                window.renderNotificaciones();
            }
        } catch (e) {}
    };

    window.actualizarBotonCarrito();
    window.renderHeaderSesion();
})();
