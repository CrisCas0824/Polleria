const $ = s => document.querySelector(s);
const panel = $('#panel'), side = $('aside');
const esc = s => String(s ?? '').replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;').replaceAll('"','&quot;');
const num = n => String(n).padStart(2,'0');
const money = n => 'S/ '+Number(n).toFixed(2);
const estados = ['PENDIENTE','PREPARANDO','LISTO','ENTREGADO'];
const nombres = ['Nuevos','En preparación','Listos','Entregado'];
const colores = ['#299762','#ec3340','#e8a500','#3183ef'];
const tipos = ['Libre','Ocupada','Reservada','Pedido listo'];
const cubiertos = '<svg viewBox="0 0 24 24" aria-hidden="true"><path d="M3 2v7q3 5 6 0V2M6 2v20M19 22V2q-6 6-6 12h6"/></svg>';
let datos, mesa, pedidos, sede, vista, usuario;
let token=sessionStorage.getItem('salon.token');
let filtro='', borradores={}, ocupado=false, secuencia=0, timer;
const borrador = () => borradores[sede+'-'+mesa.idMesa] ??= {productos:{},nota:''};
const deMesa = m => pedidos.filter(p=>m.idOperacion && p.idOperacion===m.idOperacion);
const tipo = m => deMesa(m).some(p=>p.estadoPedido==='LISTO' && (m.recojo||p.idMesa===m.idMesa))?3:m.idOperacion?1:m.estado==='RESERVADA'?2:0;
const productos = () => datos.productos.filter(p=>borrador().productos[p.idProducto]);
const boton = (accion,texto,clase='') => `<button class="${clase}" data-act="${accion}">${texto}</button>`;
function foto(p){
    const ruta = (p.imagen||'').split('/').pop();
    if (/^[\w-]+\.(png|jpg|webp|jpeg)$/i.test(ruta)) return '../images/'+ruta;
    if (/chicha/i.test(p.nombre)) return '../images/drink.jpg';
    if (/pollo/i.test(p.nombre)) return '../images/'+(/entero/i.test(p.nombre)?'chicken.jpg':'original-half.jpg');
    return '';
}
function imagen(p){
    const fotoExtra=/limonada/i.test(p.nombre)?0:/^papas fritas/i.test(p.nombre)?1:/ensalada/i.test(p.nombre)?2:-1;
    if(fotoExtra>=0) return '<span class="fotoExtra" style="background-position:center '+fotoExtra*50+'%"></span>';
    return foto(p)?`<img alt="" src="${foto(p)}">`:'';
}
document.addEventListener('error',e=>{if(e.target.tagName==='IMG') e.target.hidden=true},true);
function aviso(msg){
    clearTimeout(timer);
    $('#aviso').textContent=msg;
    $('#aviso').hidden=false;
    timer=setTimeout(()=>$('#aviso').hidden=true,3300);
}
async function api(path='',method='GET',body){
    const headers=body?{'Content-Type':'application/json'}:{};
    if(token) headers.Authorization='Bearer '+token;
    const res=await fetch((path.startsWith('/operaciones/')?'/api':'/api/salon')+path,{
        method,headers,cache:'no-store',body:JSON.stringify(body)
    });
    if(res.status===401){
        if(method==='POST' && path==='/sesion') throw Error('Correo o contraseña incorrectos.');
        cerrar('Sesión vencida. Vuelve a ingresar.');
        throw Error('Sesión vencida.');
    }
    if(res.status===403) throw Error(path==='/sesion'?'Acceso local desactivado. Verifica el perfil salon-demo.':'Tu perfil no permite esta acción.');
    if(res.status===503) throw Error('Configura dos claves de prueba diferentes de al menos 10 caracteres.');
    const text=await res.text();
    if(!res.ok) throw Error((text.startsWith('{') && JSON.parse(text).mensaje)||'Revisa la conexión con brasas_chicken.');
    return text?JSON.parse(text):null;
}
function fallo(e){
    $('#error').hidden=false;
    $('#error').textContent=e.message;
}
async function cargar(forzar=false){
    const turno=++secuencia;
    try {
        const nuevo=await api('?sede='+sede);
        if(turno!==secuencia) return;
        if(!nuevo.sedes.length) throw Error('No hay sedes activas.');
        if(!nuevo.sedes.some(s=>s.idSede===sede)){
            sede=nuevo.sedes[0].idSede;
            return cargar(true);
        }
        if(!forzar && JSON.stringify(datos)===JSON.stringify(nuevo)) return;
        $('#error').hidden=true;
        const grupos=new Map();
        for(const d of nuevo.detalles){
            if(!grupos.has(d.idPedido)) grupos.set(d.idPedido,{...d,lineas:[]});
            grupos.get(d.idPedido).lineas.push(d);
        }
        const lista=[...grupos.values()];
        if(vista==='cocina' && pedidos && lista.some(p=>p.estadoPedido==='PENDIENTE' && !pedidos.some(a=>a.idPedido===p.idPedido))) sonar();
        if(pedidos && vista!=='cocina'){
            const listo=lista.find(p=>p.estadoPedido==='LISTO' && pedidos.some(a=>a.idPedido===p.idPedido && a.estadoPedido!=='LISTO'));
            if(listo) aviso('Pedido listo · '+(listo.numero?'Mesa '+num(listo.numero):'Recojo '+listo.nombreCliente));
        }
        datos=nuevo;
        pedidos=lista;
        if(mesa?.recojo){
            const actual=datos.recojos.find(o=>o.idOperacion===mesa.idOperacion);
            if(mesa.idOperacion && !actual) vista='recojos';
            mesa=recojo(actual);
        }else mesa=datos.mesas.find(m=>m.idMesa===mesa?.idMesa)||datos.mesas.find(m=>tipo(m)===0)||datos.mesas[0];
        if(mesa && vista==='carta' && (tipo(mesa)===2 || mesa.cuentaSolicitada)) vista='mesas';
        $('#sede').innerHTML=datos.sedes.map(s=>`<option value="${s.idSede}">${esc(s.nombre==='Salón de práctica'?'Sede La Victoria':s.nombre)}</option>`).join('');
        $('#sede').value=sede;
        pintar();
    }catch(e){if(turno===secuencia) fallo(e)}
}
function tabs(cats){
    const opciones=['',...new Set(cats)];
    if(!opciones.includes(filtro)) filtro='';
    return '<div class="tabs">'+opciones.map(c=>`<button data-cat="${esc(c)}" class="${c===filtro?'active':''}">${esc(c||'Todos')}</button>`).join('')+'</div>';
}
let estadoMesas=-1;
function mesasVisibles(){
    return estadoMesas===-1?datos.mesas:datos.mesas.filter(m=>tipo(m)===estadoMesas);
}
function plano(){
    const lista=mesasVisibles();
    const leyenda=['libres','ocupadas','reservadas','con pedido listo'];
    return `<div class="row acciones"><h1>Salón</h1>${boton('reservar','Reservar mesa','reservaBtn')}${boton('nueva','＋ Nuevo pedido','primary')}</div>
    <p>Selecciona una mesa para tomar un pedido o revisar la cuenta.</p>
    <div class="legend" role="group" aria-label="Filtrar mesas por estado">
    <button data-estado="-1" aria-pressed="${estadoMesas===-1}">Todas (${datos.mesas.length})</button>${leyenda.map((t,i)=>{
        const n=datos.mesas.filter(m=>tipo(m)===i).length;
        return `<button data-estado="${i}" aria-pressed="${estadoMesas===i}" style="--c:${colores[i]}"><span>${n} ${n===1 && i<3?t.slice(0,-1):t}</span></button>`;
    }).join('')}</div>
    ${lista.length?'':'<div class="empty" role="status">No hay mesas '+leyenda[estadoMesas]+'.</div>'}
    <div class="grid tables">${lista.map(m=>`<button class="mesa ${mesa===m?'selected':''}" style="--c:${colores[tipo(m)]}" data-act="mesa:${m.idMesa}">
    ${cubiertos}<h3>Mesa ${num(m.numero)}</h3>${m.cuentaSolicitada?'Cuenta solicitada':tipos[tipo(m)]}
    <small>${m.idOperacion?money(m.total)+' · '+(m.comensales||'—')+' pers.<br>'+esc(m.mesero||'Sin asignar')+' · <i data-inicio="'+m.inicio+'">'+tiempo(m.inicio)+'</i>':m.cliente?esc(m.cliente)+' · '+esc(m.llegada):m.capacidad+' personas'}</small></button>`).join('')}</div>`;
}
function carta(){
    const filtros=tabs(datos.productos.map(p=>p.categoria));
    return `<div class="row"><h1>Carta · ${mesa.recojo?"Recojo":"Mesa "+num(mesa.numero)}</h1>${boton('volver',mesa.recojo?'← Recojos':'← Mesas')}</div>
    <input type="search" id="buscar" placeholder="Buscar en la carta" aria-label="Buscar producto" value="${esc(busqueda)}">${filtros}
    <div class="grid">${datos.productos.filter(p=>!filtro||p.categoria===filtro).map(p=>boton('mas:'+p.idProducto,
        `${imagen(p)}<small>${esc(p.categoria)}</small>${esc(p.nombre)}<span class="row">${money(p.precio)}<b>＋</b></span>`,'product')).join('')||'Sin productos disponibles'}</div>`;
}
function ticket(p,kds){
    const i=estados.indexOf(p.estadoPedido);
    const numero=String(p.idPedido).padStart(3,'0');
    const origen=p.numero?'Mesa '+num(p.numero):'Recojo · '+esc(p.nombreCliente);
    return `<div class="row"><h2>${kds?'#'+numero:'Pedido #'+numero+(p.numero?' · Mesa '+num(p.numero):'')}</h2>
    ${kds?'<span class="reloj" data-inicio="'+Number(p.inicio)+'">'+tiempo(p.inicio)+'</span>':'<small>'+esc(p.hora)+'</small>'}</div>
    ${kds?'<span class="kds-origen">'+origen+'</span>':''}
    <ul>${p.lineas.map(l=>`<li><b>${l.cantidad}×</b> ${esc(l.nombre)}${!kds && i===0 && p.lineas.length>1 && !mesa.cuentaSolicitada?boton('anular:'+p.idPedido+':'+l.idDetallePedido,'Retirar','link'):''}</li>`).join('')}</ul>
    ${p.lineas.some(l=>l.cremasSeleccionadas)?'<p class="salsas">Cremas · '+esc(p.lineas.find(l=>l.cremasSeleccionadas).cremasSeleccionadas)+'</p>':''}
    ${!kds && i<3 && !mesa.cuentaSolicitada?boton('anular:'+p.idPedido,'Anular pedido','link'):''}
    ${p.notaCocina?'<div class="note"><b>Nota:</b> '+esc(p.notaCocina)+'</div>':''}
    ${!kds?'<span class="badge">'+['Nuevo','En preparación','Listo','Entregado'][i]+'</span>':''}
    ${(kds?i<2:i===2)?boton('paso:'+p.idPedido+':'+estados[i+1],['Iniciar preparación →','Marcar como listo →','Confirmar entrega'][i],kds?'':'primary'):kds?'<p class="recoger">✓ Listo · El mesero confirma la entrega en Salón</p>':''}`;
}
function tiempo(inicio){
    const minutos=Math.max(0,Math.floor((Date.now()/1000-inicio)/60));
    return minutos>=60?Math.floor(minutos/60)+' h '+minutos%60+' min':minutos+' min';
}
setInterval(()=>relojes(),15000);
function cocina(){
    const activos=pedidos.filter(p=>p.estadoPedido!=='ENTREGADO');
    const filtros=tabs(activos.flatMap(p=>p.lineas.map(l=>l.categoria)));
    const visibles=activos.filter(p=>!filtro||p.lineas.some(l=>l.categoria===filtro));
    return `<div class="khead"><div><small>COCINA · SALÓN</small><h1>KDS COCINA</h1><p style="margin:2px 0 0;font-size:13px">Pedidos ordenados por hora de ingreso</p></div>
    <b>${visibles.length} ${visibles.length===1?'activo':'activos'}</b></div>${barraCocina()}${filtros}
    <div class="columns">${estados.slice(0,3).map((e,i)=>{
        const lista=visibles.filter(p=>p.estadoPedido===e);
        return `<div class="lane"><div class="row"><span class="dot"></span>${['NUEVOS','EN PREPARACIÓN','LISTOS'][i]}<span class="count">${lista.length}</span></div>
        ${lista.map(p=>'<article>'+ticket(p,true)+'</article>').join('')||'<div class="empty">'+['Sin pedidos nuevos','Sin pedidos en preparación','Sin pedidos listos'][i]+'</div>'}</div>`;
    }).join('')}</div>`;
}

function comanda(){
    const b=borrador(), items=productos(), historial=deMesa(mesa);
    const importe=items.reduce((s,p)=>s+p.precio*b.productos[p.idProducto],0);
    const titulo=mesa.recojo?encabezadoRecojo():`<strong>${tipo(mesa)===2?'RESERVA':'DETALLE DEL PEDIDO'}</strong><div class="row"><h2>Mesa ${num(mesa.numero)}</h2>
    <select id="cambiar" aria-label="Cambiar mesa">${datos.mesas.map(m=>`<option value="${m.idMesa}" ${m===mesa?'selected':''}>Mesa ${num(m.numero)}</option>`).join('')}</select></div>`;
    if(tipo(mesa)===2) return titulo+(mesa.cliente?`<h3>${esc(mesa.cliente)}</h3><p>${mesa.personas} personas · ${esc(mesa.llegada)}</p>`:'<p>Mesa reservada sin datos de cliente</p>')+'<p>'+esc(mesa.telefono)+'</p>'+boton('editar','Editar reserva')+boton('recibir','Registrar llegada','primary')+boton('LIBRE','Cancelar reserva');
    const total=`<div class="cuenta">${mesa.total?'<div class="row">Ya enviado a cocina <b>'+money(mesa.total)+'</b></div>':''}
    ${importe?'<div class="row">Por enviar <b>'+money(importe)+'</b></div>':''}
    <div class="row">${mesa.recojo?'Total del recojo':'Total de la mesa'} <b class="total">${money((mesa.total||0)+importe)}</b></div></div>`;
    if(mesa.cuentaSolicitada) return titulo+total+boton('imprimir','Ver precuenta')+'<p>Cuenta enviada a caja</p>'+historial.map(p=>ticket(p,false)).join('');
    const listos=historial.filter(p=>p.estadoPedido==='LISTO');
    const otros=historial.filter(p=>p.estadoPedido!=='LISTO');
    const entrega=listos.map(p=>'<section class="entrega"><strong>Listo para entregar</strong>'+ticket(p,false)+'</section>').join('');
    return titulo+entrega+opcionesCuenta(b)+items.map(p=>`<div class="line">${imagen(p)}<b>${esc(p.nombre)}</b></div>
        <div class="row qty"><div>${boton('menos:'+p.idProducto,'−')} ${b.productos[p.idProducto]} ${boton('mas:'+p.idProducto,'+')}</div>
        ${money(p.precio*b.productos[p.idProducto])}</div>`).join('')+
        (items.length!==Object.keys(b.productos).length?boton('limpiar','Descartar borrador con productos agotados'):'')+
        (vista!=='carta'?boton('carta','＋ Agregar productos'):'')+selectorCremas(items,b)+
        `<label>Notas de cocina<textarea id="nota" maxlength="200" placeholder="Ej. Sin ensalada">${esc(b.nota)}</textarea></label>${total}
        <button data-act="enviar" class="primary" ${importe && items.length===Object.keys(b.productos).length?'':'disabled'}>Enviar a cocina · ${money(importe)}</button>`+
        (otros.length?'<h3>Pedidos enviados</h3>':'')+otros.map(p=>'<div class="history">'+ticket(p,false)+'</div>').join('')+
        (!mesa.recojo && !items.length && !mesa.idOperacion?boton('reservar','Reservar mesa'):'')+
        (!items.length && mesa.idOperacion && historial.every(p=>p.estadoPedido==='ENTREGADO')?boton('cuenta','Solicitar cuenta a caja'):'');
}
function pintar(){
    if(!datos) return;
    const cocinaActiva=vista==='cocina';
    $('#perfil').textContent=cocinaActiva?'Cocina':'Atención en salón';
    document.querySelectorAll('[data-tab]').forEach(b=>b.classList.toggle('active',b.dataset.tab===vista));
    $('main').classList.toggle('kds',cocinaActiva);
    if(vista==='mesas' && (!mesa || (estadoMesas!==-1 && tipo(mesa)!==estadoMesas))) mesa=mesasVisibles()[0];
    if(vista==='agenda'){
        side.hidden=true;panel.innerHTML=agenda();return;
    }
    side.hidden=cocinaActiva||!mesa;
    if(!datos.mesas.length && !cocinaActiva && !mesa?.recojo){panel.textContent='No hay mesas en esta sede.';return}
    const editando=document.activeElement?.id==='nota';
    const cursor=$('#nota')?.selectionStart;
    const foco=document.activeElement?.id;
    const pos=['buscar','nombreRecojo'].includes(foco)?document.activeElement.selectionStart:null;
    panel.innerHTML=cocinaActiva?cocina():vista==='carta'?carta():vista==='recojos'?listaRecojos():plano();
    relojes();filtrarCarta();
    if(!side.hidden){
        side.innerHTML=comanda();
        if(pos!==null && $('#'+foco)){
            $('#'+foco).focus({preventScroll:true});$('#'+foco).setSelectionRange(pos,pos);
        }
        if(editando && $('#nota')){
            $('#nota').focus({preventScroll:true});
            $('#nota').setSelectionRange(cursor,cursor);
        }
    }
}
function ir(tab){
    if((usuario.rol==='COCINA')!==(tab==='cocina')) return;
    if(tab==='recojos' && !mesa?.recojo) mesa=recojo();
    if(tab==='mesas' && mesa?.recojo) mesa=datos.mesas.find(m=>tipo(m)===0)||datos.mesas[0];
    if(tab==='carta' && (!mesa||tipo(mesa)===2||mesa.cuentaSolicitada)){
        aviso('Selecciona una mesa disponible');tab=mesa?.recojo?'recojos':'mesas';
    }
    vista=tab;filtro='';busqueda='';
    history.replaceState(null,'','#'+vista);
    pintar();
    window.scrollTo(0,0);
}
function elegir(id){
    mesa=datos.mesas.find(m=>m.idMesa===id);
    if(mesa && tipo(mesa)!==estadoMesas) estadoMesas=-1;
    ir(vista);
    if(innerWidth<=760 && vista==='mesas') side.scrollIntoView();
}
side.oninput=e=>{if(e.target.id==='nota') borrador().nota=e.target.value};
side.onchange=e=>{if(e.target.id==='cambiar'&&!ocupado) elegir(+e.target.value)};
$('#sede').onchange=e=>{
    sede=+e.target.value;
    mesa=datos=pedidos=null;side.hidden=true;panel.textContent='Cargando…';cargar(true);
};
document.onclick=async e=>{
    const btn=e.target.closest('button');
    if(!btn||!usuario||!datos||ocupado||btn.id==='salir'||btn.closest('dialog')||!btn.closest('#terminal')) return;
    if(btn.dataset.tab) return ir(btn.dataset.tab);
    if(btn.dataset.estado!==undefined){
        const valor=Number(btn.dataset.estado);
        estadoMesas=estadoMesas===valor?-1:valor;
        pintar();
        side.scrollTop=0;
        panel.querySelector('[data-estado="'+valor+'"]').focus({preventScroll:true});
        return;
    }
    if(btn.dataset.cat!==undefined){filtro=btn.dataset.cat;return pintar()}
    const [accion,id,paso]=btn.dataset.act.split(':');
    const b=mesa?borrador():null;
    switch(accion){
        case 'hoy':case 'todas':fechaLista=accion==='hoy'?hoy():'';return pintar();
        case 'reservar':return abrirReserva();
        case 'editar':return abrirReserva(true);
        case 'agendaMesa':estadoMesas=-1;mesa=datos.mesas.find(m=>m.idMesa===+id);return ir('mesas');
        case 'recojo':mesa=recojo(datos.recojos.find(o=>o.idOperacion===+id));return ir(id?'recojos':'carta');
        case 'anular':case 'unir':case 'separar':case 'imprimir':return dialogo(accion,+id,+paso);
        case 'sonido':return sonido();
        case 'pantalla':return pantalla();
        case 'mesa':return elegir(+id);
        case 'volver':return ir(mesa?.recojo?'recojos':'mesas');
        case 'nueva':
            estadoMesas=-1;
            mesa=datos.mesas.find(m=>tipo(m)===0 && !Object.keys(borradores[sede+'-'+m.idMesa]?.productos||{}).length)||mesa;
            return ir('carta');
        case 'carta':return ir('carta');
        case 'limpiar':b.productos={};return pintar();
        case 'mas':case 'menos':
            if(!mesa.idOperacion && !mesa.recojo) b.personas??=1;
            b.productos[id]=Math.min(99,(b.productos[id]||0)+(accion==='mas'?1:-1));
            if(!b.productos[id]) delete b.productos[id];
            return pintar();
    }
    ocupado=true;secuencia++;$('#sede').disabled=true;btn.disabled=true;
    try{
        if(accion==='enviar'){
            const r=await api('/pedidos','POST',{sede,mesa:mesa.recojo?0:mesa.idMesa,operacion:mesa.idOperacion,...b});
            delete borradores[sede+'-'+mesa.idMesa];
            if(mesa.recojo){mesa=recojo({idOperacion:r.idOperacion,nombreCliente:b.cliente});vista='recojos'}
            aviso('Pedido #'+r.idPedido+' enviado a cocina');
        }else if(accion==='cuenta'){
            await api('/cuentas/'+mesa.idOperacion,'PUT');
            aviso('Cuenta solicitada');
        }else if(accion==='paso'){
            await api('/pedidos/'+id+'/'+paso+'?sede='+sede,'PUT');
        }else{
            if(accion==='recibir') b.personas=mesa.personas||1;
            if(accion==='LIBRE' && !confirm('¿Cancelar la reserva de la mesa '+num(mesa.numero)+'?')) return;
            await api('/mesas/'+mesa.idMesa+'/'+accion+'?sede='+sede+(mesa.idOperacion?'&operacion='+mesa.idOperacion:''),'PUT');
        }
        if(['recibir','LIBRE','enviar','paso'].includes(accion)) estadoMesas=-1;
        await cargar(true);
        if(accion==='recibir') ir('carta');
        if(paso==='ENTREGADO') aviso('Entrega confirmada · Pedido #'+id);
    }catch(err){await cargar(true);fallo(err)}
    finally{ocupado=false;btn.disabled=false}
};
let practica=false;
function cerrar(mensaje=''){
    if(!practica && !token){location.replace('../index.html');return}
    sonidoActivo=false;
    if(document.fullscreenElement) document.exitFullscreen().catch(()=>{});
    $('#accion').close();$('#accion form').reset();$('#contenido').replaceChildren();$('#reserva').close();busqueda='';
    secuencia++;
    sessionStorage.removeItem('salon.token');
    datos=mesa=pedidos=usuario=token=null;
    borradores={};filtro='';
    panel.replaceChildren();side.replaceChildren();
    $('#login').reset();
    $('#terminal').hidden=true;
    $('#entrada').hidden=false;
    $('#mensaje').textContent=mensaje;
    $('#error').hidden=$('#aviso').hidden=true;
    history.replaceState(null,'',location.pathname);
}
function abrir(u){
    estadoMesas=-1;
    usuario=u;sede=u.sede;
    const cocina=u.rol==='COCINA';
    vista=cocina?'cocina':'mesas';
    document.querySelectorAll('[data-tab]').forEach(b=>b.hidden=(b.dataset.tab==='cocina')!==cocina);
    $('#sede').disabled=true;
    $('#entrada').hidden=true;
    $('#terminal').hidden=false;
    $('#clave').value='';
    history.replaceState(null,'','#'+vista);
    cargar(true);
}
async function mostrarAccesos(){
    try{
        const res=await fetch('/api/salon/sesion/demostracion',{cache:'no-store'});
        if(!res.ok) return;
        practica=true;
        const cuentas=await res.json();
        for(const {correo,clave} of cuentas){
            const btn=document.createElement('button');
            btn.type='button';
            const perfil=correo.startsWith('mesero@')?'Mesero':'Cocinero';
            btn.innerHTML='<b>'+perfil+' ↗</b><span>'+esc(correo)+'</span><code>'+esc(clave)+'</code>';
            btn.onclick=()=>{
                $('#correo').value=correo;
                $('#clave').value=clave;
                $('#mensaje').textContent='';
                $('#login .primary').focus();
            };
            $('#perfiles').append(btn);
        }
        $('#accesos').hidden=!cuentas.length;
    }catch{ /* El formulario manual sigue disponible sin accesos de prueba. */ }
}
$('#login').onsubmit=async e=>{
    e.preventDefault();
    $('#login button').disabled=true;
    try{
        const r=await api('/sesion','POST',{correo:$('#correo').value,clave:$('#clave').value});
        token=r.token||null;
        if(token) sessionStorage.setItem('salon.token',token);
        abrir(r.usuario);
    }catch(err){$('#mensaje').textContent=err.message}
    finally{$('#login button').disabled=false}
};
$('#salir').onclick=async ()=>{
    if(ocupado) return;
    try{await api('/sesion','DELETE');cerrar()}
    catch(err){cerrar('Sesión local cerrada. No se pudo confirmar el cierre con el servidor.')}
};
window.addEventListener('DOMContentLoaded',async()=>{
    await mostrarAccesos();
    if(!practica){token=null;sessionStorage.removeItem('salon.token')}
    try{
        const headers=token?{Authorization:'Bearer '+token}:{};
        const r=await fetch('/api/salon/sesion',{cache:'no-store',headers});
        if(r.ok) return abrir(await r.json());
        if(r.status!==401) throw Error('No se pudo comprobar la sesión');
        cerrar();
    }catch(e){
        $('#entrada').hidden=false;
        $('#mensaje').textContent='No se pudo comprobar la sesión. Actualiza la página.';
    }
});
setInterval(()=>{if(usuario && !ocupado && (!document.hidden||vista==='cocina')) cargar()},4000);
function abrirReserva(editar=false){
    editandoReserva=editar;
    const disponibles=editar?[mesa]:datos.mesas.filter(m=>tipo(m)===0 && !Object.keys(borradores[sede+'-'+m.idMesa]?.productos||{}).length);
    if(!disponibles.length) return aviso('No hay mesas libres sin pedidos pendientes.');
    $('#reservar').reset();
    $('#problema').textContent='';
    $('#libre').innerHTML=disponibles.map(m=>'<option value="'+m.idMesa+'" data-max="'+m.capacidad+'" '+(m===mesa?'selected':'')+'>Mesa '+num(m.numero)+' · '+m.capacidad+' personas</option>').join('');
    $('#libre').onchange=()=>$('#personas').max=$('#libre').selectedOptions[0].dataset.max;
    $('#libre').onchange();
    $('#reservar h2').textContent=editar?'Editar reserva':'Reservar mesa';
    if(editar){
        $('#cliente').value=mesa.cliente||'';
        $('#telefono').value=mesa.telefono||'';
        $('#personas').value=mesa.personas||1;
        $('#llegada').value=mesa.fecha||'';
    }
    $('#reserva').showModal();
}
$('#cancelar').onclick=()=>$('#reserva').close();
$('#reservar').onsubmit=async e=>{
    e.preventDefault();
    if(ocupado) return;
    const id=Number($('#libre').value);
    ocupado=true;secuencia++;
    try{
        await api('/reservas/'+id+'?sede='+sede,'POST',{cliente:$('#cliente').value.trim(),personas:Number($('#personas').value),llegada:$('#llegada').value,telefono:$('#telefono').value,editar:editandoReserva});
        $('#reserva').close();
        vista='mesas';estadoMesas=-1;mesa=null;
        await cargar(true);
        elegir(id);
        aviso('Reserva registrada');
    }catch(err){$('#problema').textContent=err.message}
    finally{ocupado=false}
};
