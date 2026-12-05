'use strict';
(()=> {
 const $=id=>document.getElementById(id);
 const KEY='own-calendar-reminders-v1';
 const bn=n=>String(n).replace(/\d/g,d=>'০১২৩৪৫৬৭৮৯'[+d]);
 const labels={none:'একবার',daily:'প্রতিদিন',weekly:'প্রতি সপ্তাহে',monthly:'প্রতি মাসে',yearly:'প্রতি বছর'};
 let reminders=[];
 const native=()=>window.OwnCalendarNative&&typeof window.OwnCalendarNative.saveAllReminders==='function';
 function read(){try{const raw=localStorage.getItem(KEY);reminders=raw?JSON.parse(raw):[]}catch{reminders=[]}
   if(native()){try{const data=JSON.parse(window.OwnCalendarNative.getReminders());if(Array.isArray(data)){reminders=data;localStorage.setItem(KEY,JSON.stringify(data))}}catch{}}
 }
 function persist(){localStorage.setItem(KEY,JSON.stringify(reminders));if(native()){try{window.OwnCalendarNative.saveAllReminders(JSON.stringify(reminders))}catch(e){console.warn('Native reminder sync failed',e)}}}
 function dateText(r){const d=new Date(r.when);return new Intl.DateTimeFormat('bn-BD',{day:'numeric',month:'long',year:'numeric'}).format(d)+' · '+new Intl.DateTimeFormat('bn-BD',{hour:'numeric',minute:'2-digit'}).format(d)}
 function updateNotificationStatus(){const el=$('notification-status');if(!el)return;if(native()){try{const s=JSON.parse(window.OwnCalendarNative.getStatus());el.textContent=!s.notificationsEnabled?'নোটিফিকেশন অনুমতি বন্ধ':s.exactAlarmAllowed?'নোটিফিকেশন ও নির্ভুল অ্যালার্ম চালু':'নোটিফিকেশন চালু · নির্ভুল অ্যালার্মের অনুমতি বাকি';return}catch{}}el.textContent='ওয়েব সংস্করণে ব্যাকগ্রাউন্ড নোটিফিকেশন সীমিত';}
 function render(){const list=$('reminder-list');$('rem-count').textContent=bn(reminders.length)+'টি';if(!reminders.length){list.innerHTML='<p class="empty-reminders">এখনো কোনো রিমাইন্ডার যোগ করা হয়নি।</p>';return}
   list.innerHTML=reminders.slice().sort((a,b)=>a.when-b.when).map(r=>'<article class="reminder-item"><div><strong>'+escapeHtml(r.title)+'</strong><div class="reminder-meta">'+dateText(r)+' · '+labels[r.repeat]+'</div>'+(r.note?'<div class="reminder-meta">'+escapeHtml(r.note)+'</div>':'')+'</div><button class="reminder-delete" data-delete="'+r.id+'" type="button" aria-label="রিমাইন্ডার মুছুন">মুছুন</button></article>').join('');
   list.querySelectorAll('[data-delete]').forEach(b=>b.addEventListener('click',()=>remove(b.dataset.delete)));
 }
 function escapeHtml(s){return String(s).replace(/[&<>"']/g,c=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))}
 function remove(id){reminders=reminders.filter(r=>r.id!==id);persist();if(native()){try{window.OwnCalendarNative.cancelReminder(id)}catch{}}render()}
 $('rem-date').value=(()=>{const d=new Date();return d.getFullYear()+'-'+String(d.getMonth()+1).padStart(2,'0')+'-'+String(d.getDate()).padStart(2,'0')})();
 $('notification-permission')?.addEventListener('click',()=>{if(native()){window.OwnCalendarNative.requestNotificationPermission();setTimeout(updateNotificationStatus,1200)}else if('Notification'in window){Notification.requestPermission().then(updateNotificationStatus)}});
 $('notification-settings')?.addEventListener('click',()=>{if(native()){window.OwnCalendarNative.openNotificationSettings();setTimeout(updateNotificationStatus,1500)}});
 $('exact-alarm-permission')?.addEventListener('click',()=>{if(native()){window.OwnCalendarNative.openExactAlarmSettings();setTimeout(updateNotificationStatus,1500)}else alert('নির্ভুল ব্যাকগ্রাউন্ড অ্যালার্মের জন্য Android APK ব্যবহার করুন।')});
 $('reminder-form').addEventListener('submit',e=>{e.preventDefault();const title=$('rem-title').value.trim(),date=$('rem-date').value,time=$('rem-time').value;if(!title||!date||!time)return;const when=new Date(date+'T'+time+':00').getTime();if(!Number.isFinite(when)||when<=Date.now()){alert('ভবিষ্যতের একটি তারিখ ও সময় নির্বাচন করুন।');return}
   const r={id:'rem-'+Date.now()+'-'+Math.random().toString(36).slice(2,7),title,note:$('rem-note').value.trim(),when,repeat:$('rem-repeat').value,createdAt:Date.now()};
   reminders.push(r);persist();if(native()){try{window.OwnCalendarNative.scheduleReminder(r.id,r.title,r.note,String(r.when),r.repeat)}catch(err){console.error(err);alert('এই ডিভাইসে রিমাইন্ডার Schedule করা যায়নি।')}}
   else if('Notification'in window&&Notification.permission==='default'){Notification.requestPermission().catch(()=>{})}
   $('rem-title').value='';$('rem-note').value='';render();
 });
 read();render();if(native()){try{window.OwnCalendarNative.saveAllReminders(JSON.stringify(reminders))}catch(e){console.warn('Reminder reschedule failed',e)}}updateNotificationStatus();setInterval(updateNotificationStatus,5000);
})();