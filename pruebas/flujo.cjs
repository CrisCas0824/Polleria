const assert=require('node:assert/strict');
if(process.argv[2]!=='--base-desechable')throw Error('Solo ejecutar con --base-desechable en una copia nueva en 18084');
const props=Object.fromEntries(require('fs').readFileSync('src/main/resources/application-local.properties','utf8').trim().split(/\r?\n/).map(l=>l.split('=')));
async function req(path,token,method='GET',body,status=200){
 const r=await fetch('http://127.0.0.1:18084/api'+(path.startsWith('/operaciones/')||path.endsWith('/estado')||path.startsWith('/cocina/')?'':'/salon')+path,{method,headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:body?JSON.stringify(body):undefined});
 console.log(method,path,r.status);
 assert.equal(r.status,status);
 const text=await r.text();return text?JSON.parse(text):{};
}
async function login(rol){
 const s=await req('/sesion',null,'POST',{correo:rol+'@prueba.com',clave:props['salon.demo.'+rol]});
 assert.equal(s.usuario.rol,rol.toUpperCase());
 return s.token;
}
(async()=>{
const m=await login('mesero'),c=await login('cocina');
const get=()=>req('?sede=1',m),stock=async()=> (await get()).productos.find(p=>p.idProducto===1).stockActual;
const initial=await stock();
assert.equal((await get()).detalles.length,0,'Esta prueba requiere una sede vacía');
const order=(mesa,productos)=>req('/operaciones/salon',m,'POST',{sede:1,mesa,productos,personas:2,cremas:['Ají','Mayonesa'],nota:'Sin sal',cliente:'Pedro'});
const cancel=(id,motivo,detalle,status=200)=>req('/pedidos/'+id+'/anular',m,'POST',{motivo,detalle},status);
const op=id=>req('/operaciones/'+id,m);
const entrega=async id=>{
 for(const estado of ['PREPARANDO','LISTO','ENTREGADO'])await req('/pedidos/'+id+'/estado',estado==='ENTREGADO'?m:c,'PATCH',{estado});
};
const a=await order(1,{1:2,2:1});const b=await order(2,{3:1});
assert.equal(await stock(),initial-2);
const p=(await get()).detalles.find(x=>x.idPedido===a.idPedido && x.nombre.includes('Cuarto'));
assert.equal(p.cremasSeleccionadas,'Ají, Mayonesa');
await cancel(a.idPedido,'corto',null,409);
await cancel(a.idPedido,'Cambio de producto',p.idDetallePedido);
assert.equal(await stock(),initial);
const grupo=separar=>req('/cuentas/'+a.idOperacion+'/mesas',m,'POST',{mesa:separar?2:1,destino:2,separar});
await grupo(false);
assert.equal((await op(a.idOperacion)).total,99);
assert.equal((await req('/cocina/pendientes',c)).filter(x=>x.idPedido===b.idPedido).length,1);
await grupo(true);assert.equal((await op(a.idOperacion)).total,35);
await cancel(b.idPedido,'Cambio de opinión');await cancel(b.idPedido,'Segunda anulación',null,409);
const d=await order(0,{1:1});await entrega(d.idPedido);await req('/cuentas/'+d.idOperacion,m,'PUT');
await entrega(a.idPedido);await req('/cuentas/'+a.idOperacion,m,'PUT');
const e=await order(3,{1:1});await cancel(e.idPedido,'Error de registro');
assert.equal(await stock(),initial-1);
const reserva=(editar)=>req('/reservas/4?sede=1',m,'POST',{editar,cliente:'Test',llegada:'2099-12-19T18:00',telefono:'999999999',personas:2});
await reserva(false);await reserva(true);await req('/mesas/4/recibir?sede=1',m,'PUT');
assert.equal((await get()).agenda[0].accion,'Atendida');
const f=await order(5,{1:1});
await req('/sesion',m,'DELETE');await req('/sesion',c,'DELETE');
console.log('COBRO',a.idOperacion,d.idOperacion,f.idOperacion);
})();
