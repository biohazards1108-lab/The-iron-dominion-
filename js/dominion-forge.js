(()=>{'use strict';
const tabs=[...document.querySelectorAll('[data-tab]')];
const panels=[...document.querySelectorAll('[data-panel]')];
const sectionGroup={
 citadel:'world',server:'world',realms:'world',lore:'world',bestiary:'world',
 soul:'character',classes:'character',skills:'character',quests:'character',
 forge:'forge',machines:'forge',economy:'dominion',saints:'dominion',
 store:'community',vote:'community'
};
function activate(id,focus=false){
 const groupId=sectionGroup[id]||id;
 const tab=tabs.find(t=>t.dataset.tab===groupId);
 if(!tab)return;
 tabs.forEach(t=>{const on=t===tab;t.classList.toggle('active',on);t.setAttribute('aria-selected',String(on));t.tabIndex=on?0:-1});
 panels.forEach(p=>{const on=p.dataset.panel===groupId;p.hidden=!on;p.classList.toggle('active',on)});
 if(focus)tab.focus();
 history.replaceState(null,'','#'+groupId);
}
tabs.forEach((t,i)=>{
 t.addEventListener('click',()=>activate(t.dataset.tab));
 t.addEventListener('keydown',e=>{
  if(!['ArrowLeft','ArrowRight','Home','End'].includes(e.key))return;
  e.preventDefault();
  const n=e.key==='Home'?0:e.key==='End'?tabs.length-1:(i+(e.key==='ArrowRight'?1:-1)+tabs.length)%tabs.length;
  activate(tabs[n].dataset.tab,true);
 });
});
document.querySelectorAll('[data-open-tab]').forEach(b=>b.addEventListener('click',()=>{
 activate(b.dataset.openTab);
 document.querySelector('.tabs').scrollIntoView({behavior:'smooth',block:'start'});
}));
const initial=location.hash.slice(1);
activate(sectionGroup[initial]||initial||'world');
})();