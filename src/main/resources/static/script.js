'use strict';
const $ = id => document.getElementById(id);
const money = n => new Intl.NumberFormat('en-IN',{style:'currency', currency:'INR',minimumFractionDigits:0}).format(n);
const date = s => new Date(s+'T00:00:00').toLocaleDateString('en-GB',{day:'numeric',month:'short',year:'numeric'});
const now = new Date();
const today = [now.getFullYear(),String(now.getMonth()+1).padStart(2,'0'),String(now.getDate()).padStart(2,'0')].join('-');
let trips=[], users=[], selected=null, deleting=null, ready=false, timer;
for(let i=1;i<=12;i++) $('month').add(new Option(new Date(2027,i-1,1).toLocaleString('en',{month:'long'}),i));

// All requests go to the Spring Boot server that served this page.
async function api(path,method='GET',data) {
  const options={method};
  if(data){ options.headers={'Content-Type':'application/json'}; options.body=JSON.stringify(data); }
  const response=await fetch('/api/'+path,options);
  if(response.status===204) return;
  const json=await response.json().catch(()=>null);
  if(!response.ok) throw Error(json?.message || json?.detail || 'Request failed (HTTP '+response.status+')');
  if(json===null) throw Error('Expected JSON from /api/'+path);
  return json;
}

function notify(text){
  clearTimeout(timer);
  $('toast').textContent=text;
  $('toast').hidden=false;
  timer=setTimeout(()=>$('toast').hidden=true,3500);
}

function options(id,placeholder,items){
  const select=$(id), old=select.value;
  select.replaceChildren(new Option(placeholder,''));
  for(const [value,label] of items) select.add(new Option(label,value));
  select.value=old;
  if(select.selectedIndex<0) select.selectedIndex=0;
}

async function load(){
  $('reload').disabled=true;
  ready=false;
  $('state').textContent='Loading travel plans…';
  $('cards').replaceChildren();
  try {
    [users,trips]=await Promise.all([api('users'),api('trips')]);
    const names=users.map(u=>[u.userId,u.name+' · #'+u.userId]);
    options('owner','Choose a traveler',names);
    options('person','All travelers',names);
    const years=[...new Set(trips.map(t=>t.startDate.slice(0,4)))].sort();
    options('year','All years',years.map(y=>[y,y]));
    $('total').textContent=trips.length;
    $('places').textContent=new Set(trips.map(t=>t.destination.trim().toLowerCase())).size;
    $('budgetTotal').textContent=money(trips.reduce((s,t)=>s+Math.round(t.budget*100),0)/100);
    $('upcoming').textContent=trips.filter(t=>t.startDate>today).length;
    ready=true;
    render();
  } catch(e){
    ready=false;
    for(const id of ['total','places','budgetTotal','upcoming']) $(id).textContent='—';
    $('count').textContent='';
    $('state').textContent='Could not load plans. '+e.message+' Check Spring Boot, then click Refresh.';
  } finally { $('reload').disabled=false; }
}

// Combine all four filters using the list from GET /api/trips.
function render(){
  if(!ready) return;
  const term=$('search').value.trim().toLowerCase();
  const month=Number($('month').value), year=$('year').value, person=Number($('person').value);
  const rows=trips.filter(t=>t.destination.toLowerCase().includes(term)
    && (!month || Number(t.startDate.slice(5,7))===month)
    && (!year || t.startDate.startsWith(year))
    && (!person || t.user.userId===person));
  rows.sort((a,b)=>a.startDate.localeCompare(b.startDate));
  $('count').textContent=rows.length;
  $('state').textContent=rows.length?'':trips.length?'No trips match. Clear the filters to see all plans.':
    users.length?'Select New trip to plan your first journey.':'Add a traveler to start planning.';
  $('cards').replaceChildren(...rows.map(card));
}

function card(t){
  const el=$('card').content.firstElementChild.cloneNode(true);
  const set=(selector,value)=>el.querySelector(selector).textContent=value;
  const status=t.startDate>today?'Upcoming':t.endDate<today?'Completed':'In progress';
  el.querySelector('.badge').dataset.status=status;
  set('.badge',status);
  const days=1+(Date.parse(t.endDate)-Date.parse(t.startDate))/86400000;
  set('.duration',days+(days===1?' day':' days'));
  set('h3',t.destination);
  set('.route','From '+t.source+' · '+t.user.name);
  set('.dates',date(t.startDate)+' – '+date(t.endDate));
  set('.notes',t.description||'');
  set('strong',money(t.budget));
  el.querySelector('.edit').onclick=()=>openTrip(t);
  el.querySelector('.delete').onclick=()=>{
    deleting=t.tripId;
    $('warning').textContent='Remove '+t.user.name+'’s trip to '+t.destination+' on '+date(t.startDate)+'? This cannot be undone.';
    show('confirm');
  };
  return el;
}

function show(id){
  $(id).querySelector('.error').textContent='';
  $(id).showModal();
}
function openTrip(t=null){
  if(!ready) return notify('Wait for plans to load or click Refresh.');
  if(!users.length) return $('addUser').click();
  selected=t?.tripId??null;
  const form=$('tripForm');
  form.reset();
  $('owner').disabled=!!t;
  $('owner').value=t?.user.userId || $('person').value || (users.length===1?users[0].userId:'');
  if(t) for(const field of form.elements) if(field.name) field.value=t[field.name]??'';
  $('editTitle').textContent=t?'Edit trip':'New trip';
  $('save').textContent=t?'Save changes':'Create trip';
  show('editor');
}

$('addUser').onclick=()=>{ $('travForm').reset(); show('traveler'); };
$('newTrip').onclick=()=>openTrip();
$('reload').onclick=load;
$('filters').oninput=render;
$('filters').onsubmit=e=>{ e.preventDefault(); render(); };
$('filters').onreset=()=>setTimeout(render,0);
document.querySelectorAll('.cancel').forEach(b=>b.onclick=()=>b.closest('dialog').close());

function submit(id,action){
  const form=$(id), dialog=form.closest('dialog');
  dialog.oncancel=e=>{if(form.dataset.busy) e.preventDefault();};
  form.onsubmit=async e=>{
    e.preventDefault();
    if(form.dataset.busy) return;
    form.dataset.busy='1';
    const data=Object.fromEntries(new FormData(form));
    form.querySelectorAll('button').forEach(b=>b.disabled=true);
    try{
      const message=await action(data);
      dialog.close();
      $('filters').reset();
      await load();
      notify(message);
    } catch(err){ form.querySelector('.error').textContent=err.message; }
    finally{
      delete form.dataset.busy;
      form.querySelectorAll('button').forEach(b=>b.disabled=false);
    }
  };
}
submit('travForm',async data=>{
  data.name=data.name.trim();
  data.email=data.email.trim();
  if(!data.name) throw Error('Enter a name.');
  await api('users','POST',data);
  return 'Traveler added. Select New trip to start planning.';
});
submit('tripForm',async data=>{
  if(data.endDate<data.startDate) throw Error('Return must be on or after departure.');
  data.budget=Number(data.budget);
  if(selected!==null){
    await api('trips/'+selected,'PUT',data);
    return 'Trip updated.';
  }
  await api('trips/user/'+$('owner').value,'POST',data);
  return 'Trip created.';
});
submit('deleteForm',async()=>{
  await api('trips/'+deleting,'DELETE');
  return 'Trip deleted.';
});
load();
