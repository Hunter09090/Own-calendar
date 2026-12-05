'use strict';const $=id=>document.getElementById(id);const bnDigits=n=>String(n).replace(/\d/g,d=>'০১২৩৪৫৬৭৮৯'[+d]);const enMonths=['জানুয়ারি','ফেব্রুয়ারি','মার্চ','এপ্রিল','মে','জুন','জুলাই','আগস্ট','সেপ্টেম্বর','অক্টোবর','নভেম্বর','ডিসেম্বর'];const bnMonths=['বৈশাখ','জ্যৈষ্ঠ','আষাঢ়','শ্রাবণ','ভাদ্র','আশ্বিন','কার্তিক','অগ্রহায়ণ','পৌষ','মাঘ','ফাল্গুন','চৈত্র'];const weekdays=['রবি','সোম','মঙ্গল','বুধ','বৃহস্পতি','শুক্র','শনি'];const fullDays=['রবিবার','সোমবার','মঙ্গলবার','বুধবার','বৃহস্পতিবার','শুক্রবার','শনিবার'];const fmt=(d,opt,locale='bn-BD')=>new Intl.DateTimeFormat(locale,opt).format(d);const iso=d=>[d.getFullYear(),String(d.getMonth()+1).padStart(2,'0'),String(d.getDate()).padStart(2,'0')].join('-');function isLeap(y){return y%4===0&&(y%100!==0||y%400===0)}function banglaDate(d){const y=d.getFullYear(),start=new Date(y,3,14);let day=Math.round((d-start)/86400000),by=y-593;if(day<0){by=y-594;day+=365+(isLeap(y-1)?1:0)}const lens=[31,31,31,31,31,30,30,30,30,30,isLeap(y)?30:29,30];let m=0;while(m<11&&day>=lens[m])day-=lens[m++];return{day:day+1,month:bnMonths[m],year:by}}function hijriDate(d){try{return fmt(d,{day:'numeric',month:'long',year:'numeric'},'ar-SA-u-ca-islamic-umalqura')}catch{return'তথ্য পাওয়া যায়নি'}}const bdHijriMonths=[
{date:'2025-12-22',day:1,month:7,year:1447,status:'estimated'},
{date:'2026-01-21',day:1,month:8,year:1447,status:'estimated'},
{date:'2026-02-19',day:1,month:9,year:1447,status:'estimated'},
{date:'2026-03-21',day:1,month:10,year:1447,status:'estimated'},
{date:'2026-04-20',day:1,month:11,year:1447,status:'estimated'},
{date:'2026-05-19',day:1,month:12,year:1447,status:'estimated'},
{date:'2026-06-17',day:1,month:1,year:1448,status:'estimated'},
{date:'2026-07-16',day:1,month:2,year:1448,status:'estimated'},
{date:'2026-08-15',day:1,month:3,year:1448,status:'estimated'},
{date:'2026-09-13',day:1,month:4,year:1448,status:'announced'},
{date:'2026-10-13',day:1,month:5,year:1448,status:'estimated'},
{date:'2026-11-12',day:1,month:6,year:1448,status:'announced'},
{date:'2026-12-11',day:1,month:7,year:1448,status:'estimated'},
{date:'2027-01-10',day:1,month:8,year:1448,status:'estimated'},
{date:'2027-02-09',day:1,month:9,year:1448,status:'estimated'},
{date:'2027-03-10',day:1,month:10,year:1448,status:'estimated'},
{date:'2027-04-09',day:1,month:11,year:1448,status:'estimated'},
{date:'2027-05-08',day:1,month:12,year:1448,status:'estimated'},
{date:'2027-06-07',day:1,month:1,year:1449,status:'estimated'}
];
const hijriMonthBn=['মুহাররম','সফর','রবিউল আউয়াল','রবিউস সানি','জমাদিউল আউয়াল','জমাদিউস সানি','রজব','শাবান','রমজান','শাওয়াল','জিলকদ','জিলহজ'];
function getHijriOffset(){const n=Number(localStorage.getItem('own-calendar-hijri-offset')||0);return[-2,-1,0,1,2].includes(n)?n:0}
function hijriInfo(d){
 d=new Date(d.getFullYear(),d.getMonth(),d.getDate()+getHijriOffset());
 const target=Date.UTC(d.getFullYear(),d.getMonth(),d.getDate());
 let idx=-1;
 for(let i=0;i<bdHijriMonths.length;i++){const p=bdHijriMonths[i].date.split('-').map(Number);if(Date.UTC(p[0],p[1]-1,p[2])<=target)idx=i;else break}
 if(idx>=0&&idx<bdHijriMonths.length){
   const a=bdHijriMonths[idx],p=a.date.split('-').map(Number),start=Date.UTC(p[0],p[1]-1,p[2]),day=Math.floor((target-start)/86400000)+1;
   return{text:bnDigits(day)+' '+hijriMonthBn[a.month-1]+' '+bnDigits(a.year),status:a.status};
 }
 try{
   // Future/past dates beyond the Bangladesh month-start table use Umm al-Qura shifted
   // one day later as a Bangladesh planning estimate; moon-sighting announcements may differ.
   const local=new Date(d.getFullYear(),d.getMonth(),d.getDate()-1,12);
   const parts=new Intl.DateTimeFormat('en-u-ca-islamic-umalqura-nu-latn',{day:'numeric',month:'numeric',year:'numeric'}).formatToParts(local);
   const get=t=>Number(parts.find(x=>x.type===t)?.value);
   const day=get('day'),month=get('month'),year=get('year');
   if(day&&month&&year)return{text:bnDigits(day)+' '+hijriMonthBn[month-1]+' '+bnDigits(year),status:'estimated'};
 }catch(e){}
 try{return{text:fmt(d,{day:'numeric',month:'long',year:'numeric'},'ar-SA-u-ca-islamic-umalqura'),status:'estimated'}}catch(e){return{text:'হিজরি তারিখ পাওয়া যায়নি',status:'unavailable'}}
}
function hijriBn(d){return hijriInfo(d).text}const dailyHadiths=[
{text:'নিশ্চয়ই সব কাজের ফল নিয়তের ওপর নির্ভরশীল।',ref:'সহিহ বুখারি, হাদিস ১'},
{text:'মুসলিম সে, যার জিহ্বা ও হাত থেকে অন্য মুসলিম নিরাপদ থাকে।',ref:'সহিহ বুখারি, হাদিস ১০'},
{text:'তোমাদের কেউ প্রকৃত মুমিন হবে না, যতক্ষণ না সে নিজের জন্য যা ভালোবাসে, ভাইয়ের জন্যও তা ভালোবাসে।',ref:'সহিহ বুখারি, হাদিস ১৩'},
{text:'সহজ করো, কঠিন করো না; সুসংবাদ দাও, বিমুখ করো না।',ref:'সহিহ বুখারি, হাদিস ৬৯'},
{text:'তোমাদের মধ্যে উত্তম সে, যে কুরআন শেখে এবং শেখায়।',ref:'সহিহ বুখারি, হাদিস ৫০২৭'},
{text:'যে আল্লাহ ও শেষ দিবসে বিশ্বাস করে, সে যেন ভালো কথা বলে অথবা নীরব থাকে।',ref:'সহিহ বুখারি, হাদিস ৬০১৮'},
{text:'রাগ করো না।',ref:'সহিহ বুখারি, হাদিস ৬১১৬'},
{text:'ভালো কথা বলা সদকা।',ref:'সহিহ বুখারি ও সহিহ মুসলিম; রিয়াদুস সালিহিন ২৪৮'},
{text:'প্রত্যেক ভালো কাজই সদকা।',ref:'রিয়াদুস সালিহিন ১৩৪; বুখারি ও মুসলিমের বর্ণনা'},
{text:'আল্লাহ কোমল; তিনি কোমলতা ভালোবাসেন।',ref:'সহিহ মুসলিম, হাদিস ২৫৯৩'},
{text:'পবিত্রতা ঈমানের অর্ধেক।',ref:'সহিহ মুসলিম, হাদিস ২২৩'},
{text:'রাস্তা থেকে কষ্টদায়ক বস্তু সরিয়ে দেওয়াও সদকা।',ref:'সহিহ মুসলিম, হাদিস ১০০৯'},
{text:'আল্লাহর কাছে সবচেয়ে প্রিয় আমল হলো নিয়মিত করা আমল, যদিও তা অল্প।',ref:'সহিহ বুখারি, হাদিস ৬৪৬৪'},
{text:'যে দয়া করে না, তার প্রতি দয়া করা হয় না।',ref:'সহিহ বুখারি, হাদিস ৬০১৩'},
{text:'মানুষের নিজের হাতের উপার্জিত খাবারের চেয়ে উত্তম খাবার আর নেই।',ref:'সহিহ বুখারি, হাদিস ২০৭২'},
{text:'হাসিমুখে তোমার ভাইয়ের সঙ্গে দেখা করাও সদকা।',ref:'জামে আত-তিরমিজি, হাদিস ১৯৫৬'},
{text:'তোমরা খাবার খাওয়াও এবং পরিচিত-অপরিচিত সবাইকে সালাম দাও।',ref:'সহিহ বুখারি, হাদিস ১২'},
{text:'সত্যবাদিতা নেকির দিকে নিয়ে যায়, আর নেকি জান্নাতের দিকে নিয়ে যায়।',ref:'সহিহ বুখারি, হাদিস ৬০৯৪'},
{text:'দুটি নিয়ামতের ব্যাপারে বহু মানুষ ক্ষতিগ্রস্ত—সুস্থতা ও অবসর।',ref:'সহিহ বুখারি, হাদিস ৬৪১২'},
{text:'যে ব্যক্তি মানুষের প্রতি কৃতজ্ঞ নয়, সে আল্লাহর প্রতিও কৃতজ্ঞ নয়।',ref:'জামে আত-তিরমিজি, হাদিস ১৯৫৪'}
];
function updateDailyMessage(){
 const h=new Date(),hour=h.getHours();
 $('greeting').textContent=hour<12?'শুভ সকাল':hour<16?'শুভ দুপুর':hour<18?'শুভ বিকেল':hour<21?'শুভ সন্ধ্যা':'শুভ রাত্রি';
 const day=Math.floor((new Date(h.getFullYear(),h.getMonth(),h.getDate())-new Date(h.getFullYear(),0,0))/86400000);
 const item=dailyHadiths[(day-1)%dailyHadiths.length];
 $('hadith-text').textContent='“'+item.text+'”';
 $('hadith-ref').textContent='আজকের হাদিস · '+item.ref;
}
const fixed={'01-01':['ইংরেজি নববর্ষ','বিশেষ দিবস'],'02-21':['শহীদ দিবস ও আন্তর্জাতিক মাতৃভাষা দিবস','জাতীয় দিবস'],'03-26':['স্বাধীনতা ও জাতীয় দিবস','সরকারি ছুটি'],'04-14':['বাংলা নববর্ষ','সরকারি ছুটি'],'05-01':['মে দিবস','সরকারি ছুটি'],'12-16':['বিজয় দিবস','সরকারি ছুটি'],'12-25':['বড়দিন','সরকারি ছুটি']};let annualHolidays={};let current=new Date();current=new Date(current.getFullYear(),current.getMonth(),current.getDate());let selected=new Date(current);function getEvents(d){const k=String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0'),annual=(annualHolidays[String(d.getFullYear())]||{})[iso(d)]||[];return annual.length?annual:(fixed[k]?[fixed[k]]:[])}function updateHero(){updateDailyMessage();$('today-en').textContent=fmt(current,{day:'numeric',month:'long',year:'numeric'},'en-GB');const b=banglaDate(current);$('today-bn').textContent=bnDigits(b.day)+' '+b.month+' '+bnDigits(b.year);$('today-hijri').textContent=hijriBn(current)}function fillSelects(){$('month').innerHTML=enMonths.map((m,i)=>'<option value="'+i+'">'+m+'</option>').join('');for(let n=current.getFullYear()-100;n<=current.getFullYear()+100;n++){let o=document.createElement('option');o.value=n;o.textContent=bnDigits(n);$('year').append(o)}}function render(){const y=selected.getFullYear(),m=selected.getMonth(),offset=new Date(y,m,1).getDay(),days=new Date(y,m+1,0).getDate(),prevDays=new Date(y,m,0).getDate();$('month').value=m;$('year').value=y;$('month-title').textContent=enMonths[m]+' '+bnDigits(y);$('week').innerHTML=weekdays.map(x=>'<div>'+x+'</div>').join('');let html='';for(let i=0;i<42;i++){let d,dim=false;if(i<offset){d=new Date(y,m-1,prevDays-offset+i+1);dim=true}else if(i>=offset+days){d=new Date(y,m+1,i-offset-days+1);dim=true}else d=new Date(y,m,i-offset+1);const b=banglaDate(d),ev=getEvents(d),cls=['day',dim?'out':'',iso(d)===iso(current)?'today':'',iso(d)===iso(selected)?'selected':''].filter(Boolean).join(' ');html+='<button class="'+cls+'" data-date="'+iso(d)+'"><span class="en">'+d.getDate()+'</span><span class="bn">'+bnDigits(b.day)+' '+b.month.slice(0,2)+'</span><span class="ar">'+hijriBn(d).replace(/\s+/g,' ').slice(0,15)+'</span>'+(ev.length?'<i class="dot"></i>':'')+'</button>'}$('days').innerHTML=html;$('days').querySelectorAll('[data-date]').forEach(el=>el.onclick=()=>{selected=new Date(el.dataset.date+'T12:00:00');render();$('detail-modal').hidden=false});renderDetail();renderYear()}function renderDetail(){const d=selected,b=banglaDate(d);$('detail-en').textContent=fmt(d,{day:'numeric'},'en-GB');$('detail-week').textContent=fmt(d,{month:'long',year:'numeric'},'en-GB');$('detail-bn').textContent=bnDigits(b.day)+' '+b.month+' '+bnDigits(b.year);const hi=hijriInfo(d);$('detail-hijri').textContent=hi.text+(hi.status==='announced'?' · চাঁদ দেখা কমিটির ঘোষিত':hi.status==='estimated'?' · সম্ভাব্য তারিখ':'');$('detail-full').textContent=fmt(d,{day:'numeric',month:'long',year:'numeric'},'en-GB');$('detail-day').textContent=fullDays[d.getDay()];const ev=getEvents(d);$('events').innerHTML=ev.length?ev.map(e=>'<div class="event"><b>'+e[0]+'</b><span>'+e[1]+'</span></div>').join(''):'<div class="note">এই দিনের জন্য সংরক্ষিত ছুটি/বিশেষ দিবসের তথ্য নেই। সরকারি ছুটির পূর্ণ তালিকা বার্ষিক প্রজ্ঞাপন যাচাই করে যুক্ত করতে হবে।</div>'}function renderYear(){const grid=$('yeargrid');grid.innerHTML=bnMonths.map((name,i)=>{const m=(i+3)%12,gy=m<3?selected.getFullYear()+1:selected.getFullYear();return'<button class="yearmonth" data-month="'+m+'" data-year="'+gy+'"><b>'+name+'</b><span>'+enMonths[m]+' '+bnDigits(gy)+'</span></button>'}).join('');grid.querySelectorAll('button').forEach(b=>b.onclick=()=>{selected=new Date(+b.dataset.year,+b.dataset.month,1);render()})}$('prev').onclick=()=>{selected.setMonth(selected.getMonth()-1);render()};$('next').onclick=()=>{selected.setMonth(selected.getMonth()+1);render()};$('month').onchange=e=>{selected.setMonth(+e.target.value);render()};$('year').onchange=e=>{selected.setFullYear(+e.target.value);render()};$('today').onclick=()=>{selected=new Date(current);render()};$('yearview').onclick=()=>{$('yeargrid').hidden=!$('yeargrid').hidden};$('searchbtn').onclick=()=>{const raw=$('search').value.trim().replace(/[০-৯]/g,d=>'০১২৩৪৫৬৭৮৯'.indexOf(d)),m=raw.match(/^(\d{1,2})[-/.](\d{1,2})[-/.](\d{4})$/);if(!m){alert('তারিখ দিন: DD-MM-YYYY');return}const d=new Date(+m[3],+m[2]-1,+m[1]);if(d.getDate()!==+m[1]||d.getMonth()!==+m[2]-1){alert('সঠিক তারিখ দিন');return}selected=d;render()};$('search').addEventListener('keydown',e=>{if(e.key==='Enter')$('searchbtn').click()});function applyTheme(mode){const chosen=mode==='system'?(window.matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light'):mode;document.documentElement.dataset.theme=chosen;localStorage.setItem('own-calendar-theme',mode);if($('theme-choice'))$('theme-choice').value=mode}
$('settings-open').onclick=()=>{$('settings-modal').hidden=false;$('hijri-offset').value=String(getHijriOffset());$('theme-choice').value=localStorage.getItem('own-calendar-theme')||'light'};
$('settings-close').onclick=()=>$('settings-modal').hidden=true;
$('settings-modal').addEventListener('click',e=>{if(e.target.id==='settings-modal')$('settings-modal').hidden=true});
$('hijri-offset').onchange=e=>{localStorage.setItem('own-calendar-hijri-offset',e.target.value);updateHero();render()};
$('theme-choice').onchange=e=>applyTheme(e.target.value);
applyTheme(localStorage.getItem('own-calendar-theme')||'light');
window.matchMedia('(prefers-color-scheme: dark)').addEventListener?.('change',()=>{if(localStorage.getItem('own-calendar-theme')==='system')applyTheme('system')});
$('test-notification').onclick=()=>{if(window.OwnCalendarNative?.testNotification){const result=window.OwnCalendarNative.testNotification();$('alarm-test-status').textContent=result==='posted'?'টেস্ট নোটিফিকেশন পাঠানো হয়েছে। ফোনের Notification Shade দেখুন।':'নোটিফিকেশন পাঠানো যায়নি: '+result}else{$('alarm-test-status').textContent='এই সুবিধার জন্য সর্বশেষ Android APK ব্যবহার করুন।'}};
$('test-alarm').onclick=()=>{if(window.OwnCalendarNative?.scheduleTestAlarm){const result=window.OwnCalendarNative.scheduleTestAlarm();$('alarm-test-status').textContent=result==='scheduled'?'১ মিনিট পর টেস্ট অ্যালার্ম Schedule হয়েছে। অ্যাপ বন্ধ করে অপেক্ষা করুন।':'অ্যালার্ম Schedule হয়নি: '+result}else{$('alarm-test-status').textContent='এই সুবিধার জন্য সর্বশেষ Android APK ব্যবহার করুন।'}};$('close-detail').onclick=()=>$('detail-modal').hidden=true;$('detail-modal').addEventListener('click',e=>{if(e.target.id==='detail-modal')$('detail-modal').hidden=true});document.addEventListener('keydown',e=>{if(e.key==='Escape'){$('detail-modal').hidden=true;$('settings-modal').hidden=true}});fillSelects();updateHero();setInterval(updateHero,60000);render();fetch('data/holidays.json').then(r=>{if(!r.ok)throw new Error('Holiday data unavailable');return r.json()}).then(data=>{annualHolidays=data.years||{};render()}).catch(()=>{});