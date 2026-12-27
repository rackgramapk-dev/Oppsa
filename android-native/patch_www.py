import sys
p=sys.argv[1]
s=open(p,encoding='utf-8').read()
def rep(a,b):
    global s
    assert s.count(a)==1,'patch point missing: '+a[:60]
    s=s.replace(a,b)
rep('function callStat(){if(!CALL)return;clearInterval(cTick);const t0=Date.now();',
    'let cnOn=false;\nfunction callNotif(on){const N=window.Capacitor&&Capacitor.Plugins&&Capacitor.Plugins.CallNotif;if(!N)return;\n if(!cnOn){cnOn=true;N.addListener("action",e=>{if(!CALL)return;if(e.name==="end")endCall();else if(e.name==="mute"){$("k_mic").click();setTimeout(()=>callNotif(true),300)}})}\n (on?N.start({title:$("k_name").textContent,muted:$("k_mic").classList.contains("off")}):N.stop()).catch(()=>{})}\nfunction callStat(){if(!CALL)return;clearInterval(cTick);const t0=Date.now();callNotif(true);')
rep('const c=CALL;if(!c)return;CALL=null;',
    'const c=CALL;if(!c)return;CALL=null;callNotif(false);')
rep(' await room.localParticipant.setMicrophoneEnabled(true);\n if(kind==="video")',
    ' await room.localParticipant.setMicrophoneEnabled(true);\n if(CALL&&CALL.room===room)callNotif(true);\n if(kind==="video")')
rep('const t0=Date.now();callNotif(true);',
    'const t0=Date.now();CALL.live=true;callNotif(true);')
rep('muted:$("k_mic").classList.contains("off")}',
    'muted:$("k_mic").classList.contains("off"),live:!!(CALL&&CALL.live)}')
rep('if(!appBack()){try{A.exitApp()}catch(e){}}',
    'if(!appBack()){try{CALL?A.minimizeApp():A.exitApp()}catch(e){}}')
rep(' async function run(j){\n  const paths=[]',
    ' function upBar(t,end){let b=document.getElementById("upbar");if(!b){b=document.createElement("div");b.id="upbar";b.style.cssText="position:fixed;left:12px;right:12px;top:calc(8px + env(safe-area-inset-top,0px));z-index:300;padding:10px 14px;border-radius:12px;background:#27272a;color:#fff;font-size:14px;pointer-events:none";document.body.appendChild(b)}b.textContent=t;b.hidden=false;clearTimeout(upBar.t);if(end)upBar.t=setTimeout(()=>b.hidden=true,2500)}\n async function run(j){\n  upBar("Uploading… 0%");\n  const paths=[]')
rep('last=j.pct;paint(j)}};',
    'last=j.pct;paint(j);upBar("Uploading… "+Math.round(j.pct*100)+"%")}};')
rep('   toast(warn?"Shared, but settings weren\'t saved":',
    '   upBar("Upload done ✓",1);\n   toast(warn?"Shared, but settings weren\'t saved":')
rep('j.st="fail";j.pct=0;redraw();',
    'j.st="fail";j.pct=0;redraw();upBar("Upload failed",1);')
open(p,'w',encoding='utf-8').write(s)
