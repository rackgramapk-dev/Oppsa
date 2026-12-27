import sys
p=sys.argv[1]
s=open(p,encoding='utf-8').read()
def rep(a,b,n=1):
    global s
    assert s.count(a)==n,'patch point missing: '+a[:60]
    s=s.replace(a,b)
# bell bubble: draw on top of the page so the header cannot cut it
rep('b.appendChild(e);setTimeout(()=>e.remove(),4000)}',
    'const r=b.getBoundingClientRect();e.style.cssText="position:fixed;top:"+(r.bottom+6)+"px;right:"+Math.max(8,innerWidth-r.right-4)+"px";document.body.appendChild(e);setTimeout(()=>e.remove(),4000)}')
# remember "seen" on the account, so it survives reinstall
rep('store.set("actSeen",it.length?new Date(it[0].at).getTime():Date.now());',
    'store.set("actSeen",it.length?new Date(it[0].at).getTime():Date.now());cloudSave();',2)
rep('if(mx&&(GREAD[gid]||0)<mx){GREAD[gid]=mx;saveGR()}}',
    '''if(mx&&(GREAD[gid]||0)<mx){GREAD[gid]=mx;saveGR();cloudSave()}}
let cloudUid=null,cloudT=0;
function cloudSave(){clearTimeout(cloudT);cloudT=setTimeout(()=>{if(!me||cloudUid!==me.id)return;sb.auth.updateUser({data:{rg_gr:GREAD,rg_act:+store.get("actSeen")||0}}).catch(()=>{})},3000)}
setInterval(async()=>{if(!me||cloudUid===me.id)return;const id=me.id;try{const r=await sb.auth.getUser(),u=r.data&&r.data.user;if(!u||!me||u.id!==id||me.id!==id)return;
 const m=u.user_metadata||{},g=m.rg_gr||{};for(const k in g)if(g[k]>(GREAD[k]||0))GREAD[k]=g[k];if((m.rg_act||0)>(+store.get("actSeen")||0))store.set("actSeen",m.rg_act);
 cloudUid=id;saveGR();cloudSave();render()}catch(e){}},2000);''')
open(p,'w',encoding='utf-8').write(s)
