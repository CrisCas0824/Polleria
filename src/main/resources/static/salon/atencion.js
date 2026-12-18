let busqueda='',editandoReserva=false,audioCocina=null,sonidoActivo=false;
const cremas=['Ají','Mayonesa','Kétchup','Mostaza','Rocoto','Chimichurri'];
const normalizar=s=>s.normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase().trim();

function filtrarCarta(){
    if(!$('#buscar')) return;
    const tarjetas=[...panel.querySelectorAll('.product')];
    tarjetas.forEach(t=>t.hidden=!normalizar(t.textContent).includes(normalizar(busqueda)));
    $('#sinResultados')?.remove();
    if(tarjetas.length && tarjetas.every(t=>t.hidden)) panel.insertAdjacentHTML('beforeend','<p id="sinResultados">No se encontraron productos en esta categoría.</p>');
}
panel.addEventListener('input',e=>{
    if(e.target.id==='buscar'){busqueda=e.target.value;filtrarCarta()}
    if(e.target.id==='dia') mostrarDia(e.target.value);
});
side.addEventListener('input',e=>{
    if(!mesa) return;
    const b=borrador();
    if(e.target.id==='nombreRecojo') b.cliente=e.target.value;
    if(e.target.id==='comensales') b.personas=Number(e.target.value);
    if(e.target.name==='crema') b.cremas=[...side.querySelectorAll('[name=crema]:checked')].map(el=>el.value);
});
function selectorCremas(items,b){
    if(!items.some(p=>!/bebida/i.test(p.categoria))) return '';
    return `<fieldset><legend>Cremas</legend>${cremas.map(c=>`<label><input type="checkbox" name="crema" value="${c}" ${b.cremas?.includes(c)?'checked':''}>${c}</label>`).join('')}</fieldset>`;
}
function recojo(op={}){
    return {...op,recojo:true,idMesa:-(op.idOperacion||0)};
}
function encabezadoRecojo(){
    return '<strong>PARA RECOGER</strong>'+(mesa.idOperacion?'<h2>'+esc(mesa.nombreCliente)+'</h2><p>Cuenta #'+mesa.idOperacion+'</p>':
        `<label>Nombre de quien recoge<input maxlength="100" id="nombreRecojo" placeholder="Nombre y apellido" value="${esc(borrador().cliente)}"></label>`);
}
function listaRecojos(){
    return `<div class="row"><h1>Recojos</h1>${boton('recojo','＋ Nuevo recojo','primary')}</div>
        <p>Pedidos para llevar sin asignar una mesa.</p><div class="grid">
        ${datos.recojos.map(o=>{
            const m=recojo(o);
            const lista=deMesa(m);
            const estado=o.cuentaSolicitada?'En caja':lista.every(p=>p.estadoPedido==='ENTREGADO')?'Entregado':tipo(m)===3?'Listo para recoger':'En cocina';
            return boton('recojo:'+o.idOperacion,`<small>Cuenta #${o.idOperacion}</small><h3>${esc(o.nombreCliente)}</h3><p>${estado}</p>${money(o.total)}`,mesa.idOperacion===o.idOperacion?'selected':'');
        }).join('')||'<p>No hay recojos abiertos.</p>'}</div>`;
}
function opcionesCuenta(b){
    if(!mesa.idOperacion){
        if(mesa.recojo) return '';
        return `<label class="row">Comensales<select id="comensales">${Array.from({length:mesa.capacidad},(_,i)=>`<option ${i+1===b.personas?'selected':''}>${i+1}</option>`).join('')}</select></label>`;
    }
    const grupo=datos.mesas.filter(m=>m.idOperacion===mesa.idOperacion);
    return `<div class="grupo">${grupo.length>1?'<p>Mesas unidas · '+grupo.map(m=>num(m.numero)).join(' + ')+'</p>':''}
        ${!mesa.recojo && datos.mesas.some(m=>m.idOperacion && m.idOperacion!==mesa.idOperacion && !m.cuentaSolicitada)?boton('unir','Unir cuentas'):''}
        ${grupo.length>1?boton('separar','Separar mesa '+num(mesa.numero)):''}
        ${boton('imprimir','Ver precuenta')}</div>`;
}

async function dialogo(accion,id,detalle){
    const op=mesa.idOperacion,origen=mesa.idMesa;
    const d=$('#accion'),form=$('#formAccion');
    let html='',aceptar='Confirmar';
    if(accion==='anular'){
        aceptar=detalle?'Retirar producto':'Anular pedido';
        html=`<h2>${aceptar} · #${id}</h2><p>La operación quedará registrada y se devolverá el stock descontado.</p>
        <label>Motivo<textarea required minlength="8" maxlength="200" id="motivo" placeholder="Mínimo 8 caracteres"></textarea></label>`;
    }else if(accion==='unir'){
        const otras=datos.mesas.filter(m=>m.idOperacion && !m.cuentaSolicitada && m.idOperacion!==op);
        html=`<h2>Unir cuentas</h2><p>Se combinarán los pedidos de ambas cuentas. Cada pedido conservará su mesa de origen.</p>
        <label>Unir con<select id="destino">${otras.map(m=>`<option value="${m.idMesa}">Mesa ${num(m.numero)} · Cuenta #${m.idOperacion} · ${money(m.total)}</option>`).join('')}</select></label>`;
    }else if(accion==='separar'){
        html=`<h2>Separar mesa ${num(mesa.numero)}</h2><p>Los pedidos de esta mesa pasarán a una cuenta independiente con sus precios originales.</p>`;
    }else{
        try{
            const dto=await api('/operaciones/'+op);
            aceptar='Imprimir';
            html=`<div class="pre"><strong>BROS CHICKEN</strong><h2>Precuenta #${op}</h2>
            <p>${mesa.recojo?'Recojo · '+esc(dto.nombreCliente):'Mesas · '+datos.mesas.filter(m=>m.idOperacion===op).map(m=>num(m.numero)).join(', ')}</p>
            ${dto.items.map(i=>`<div class="row"><span>${i.cantidad} × ${esc(i.producto)}<br><small>${money(i.precioUnitario)} c/u</small></span><b>${money(i.cantidad*i.precioUnitario)}</b></div>`).join('')}
            <div class="row"><b>Total</b><h2>${money(dto.total)}</h2></div>
            <small>Solo pedidos confirmados · Sin valor fiscal</small></div>`;
        }catch(e){return fallo(e)}
    }
    $('#contenido').innerHTML=html;
    $('#conflicto').textContent='';
    $('#aceptar').textContent=aceptar;
    form.onsubmit=async e=>{
        e.preventDefault();
        if(accion==='imprimir') return window.print();
        if(ocupado) return;
        ocupado=true;secuencia++;
        try{
            if(accion==='anular') await api('/pedidos/'+id+'/anular','POST',{motivo:$('#motivo').value.trim(),detalle:detalle||null});
            else await api('/cuentas/'+op+'/mesas','POST',{mesa:origen,destino:Number($('#destino')?.value||0),separar:accion==='separar'});
            d.close();estadoMesas=-1;
            await cargar(true);aviso('Cuenta actualizada');
        }catch(err){$('#conflicto').textContent=err.message}
        finally{ocupado=false}
    };
    d.showModal();
}

function hoy(){
    return new Intl.DateTimeFormat('sv-SE',{timeZone:'America/Lima'}).format(new Date());
}
let fechaLista=hoy();
function mostrarDia(dia){
    fechaLista=dia;
    $('#listaDia').innerHTML=reservasDia();
}
function reservasDia(){
    return datos.mesas.filter(m=>m.estado==='RESERVADA' && (!fechaLista || m.fecha?.startsWith(fechaLista)))
        .sort((a,b)=>(a.fecha||'').localeCompare(b.fecha||'')).map(m=>`<article>
        <div class="row"><h3>Mesa ${num(m.numero)}</h3><b>${esc(m.llegada)}</b></div>
        <p>${esc(m.cliente||'Sin datos de cliente')} · ${m.personas||'—'} pers. · ${esc(m.telefono||'Sin teléfono')}</p>
        ${boton('agendaMesa:'+m.idMesa,'Gestionar reserva')}</article>`).join('')||'<p class="empty">Sin reservas para esta fecha.</p>';
}
function agenda(){
    return `<div class="row"><h1>Reservas</h1>${boton('reservar','＋ Reservar mesa','primary')}</div>
    <div class="row filtrosDia"><label>Fecha <input id="dia" type="date" value="${fechaLista}"></label>${boton('hoy','Hoy')}${boton('todas','Todas las fechas')}</div>
    <div id="listaDia">${reservasDia()}</div>
    <h2>Historial</h2><p>Últimos 200 movimientos de la sede.</p>
    ${datos.agenda.map(r=>`<article class="registro"><b>${esc(r.accion)} · Mesa ${num(r.numero)}</b>
    <span>${esc(r.cliente)} · ${r.personas} pers. · ${esc(r.telefono)}</span><span>Llegada ${esc(r.llegada)}</span><small>Registro ${esc(r.registro)}</small></article>`).join('')||'<p>Aún no hay movimientos.</p>'}`;
}

function relojes(){
    document.querySelectorAll('[data-inicio]').forEach(el=>{
        const minutos=(Date.now()/1000-el.dataset.inicio)/60;
        el.textContent=tiempo(el.dataset.inicio);
        el.dataset.demora=minutos>=20?'alta':minutos>=10?'media':'normal';
    });
}
function barraCocina(){
    const hora=Number(new Intl.DateTimeFormat('es-PE',{timeZone:'America/Lima',hour:'2-digit',hourCycle:'h23'}).format(new Date()));
    const turno=hora<12?'Mañana':hora<18?'Tarde':'Noche';
    const n=datos.turno.find(t=>t.nombre===turno)?.cantidad||0;
    return `<div class="mandos"><span>Turno ${turno.toLowerCase()} · <b>${n} entregados</b></span>
    ${boton('sonido',sonidoActivo?'Silenciar avisos':'Activar sonido')}${boton('pantalla',document.fullscreenElement?'Salir de pantalla completa':'Pantalla completa')}</div>`;
}
async function sonido(){
    try{
        audioCocina??=new AudioContext();
        await audioCocina.resume();
        sonidoActivo=!sonidoActivo;
        if(sonidoActivo) sonar();
        pintar();
    }catch{aviso('El navegador bloqueó el sonido')}
}
function sonar(){
    if(!sonidoActivo || !audioCocina) return;
    [660,880].forEach((hz,i)=>{
        const o=audioCocina.createOscillator(),g=audioCocina.createGain(),t=audioCocina.currentTime+i*.16;
        o.frequency.value=hz;g.gain.setValueAtTime(.08,t);g.gain.exponentialRampToValueAtTime(.001,t+.22);
        o.connect(g).connect(audioCocina.destination);o.start(t);o.stop(t+.23);
    });
}
async function pantalla(){
    try{
        if(document.fullscreenElement) await document.exitFullscreen();
        else await document.documentElement.requestFullscreen();
    }catch{aviso('Usa F11 para cambiar a pantalla completa')}
}
document.addEventListener('fullscreenchange',()=>{if(vista==='cocina' && datos) pintar()});
