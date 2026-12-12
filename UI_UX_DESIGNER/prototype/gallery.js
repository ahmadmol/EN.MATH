const dataElement=document.querySelector('#dataset')
const {images,baseline,level:fixedLevel}=JSON.parse(dataElement.textContent)
const controls=Object.fromEntries([...document.querySelectorAll('.filters input, .filters select')].map(element=>[element.id,element]))
const labels={
  stage:{G9:'التاسع',BAC:'البكالوريا',SHARED:'مشترك',TEACHER:'المعلم'},
  language:{ar:'العربية',en:'الإنجليزية'},
  theme:{light:'فاتح',dark:'داكن'},
  viewport:{phone:'هاتف',small:'هاتف صغير','large-font':'خط مكبّر',wide:'شاشة عريضة',landscape:'عرض أفقي',reduced:'حركة مخفضة'},
  scope:{release:'مرجع / متاح حاليًا',debug:'عرض تطوير',internal:'عرض داخلي',proposed:'تصوّر',content:'يعتمد على اعتماد المحتوى'},
}
const safe=value=>String(value??'').replace(/[&<>"']/g,key=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'})[key])
for(const key of Object.keys(controls).filter(key=>key!=='query')){
  const values=[...new Set(images.map(item=>String(item[key])))].sort()
  controls[key].append(new Option(key==='level'?'مقارنة المستويات':'الكل',''))
  for(const value of values)controls[key].append(new Option(labels[key]?.[value] || value,value))
}
controls.language.value='ar'
controls.theme.value='light'
controls.viewport.value='phone'
if(fixedLevel){controls.level.value=String(fixedLevel);controls.level.disabled=true}
const preferred=['G9-HOME-001','BAC-HOME-001','G9-HOME-003','PRA-003','TOOLS-002','TOOLS-006','BAC-EXAM-003','GAME-002','PLAN-006']
const result=document.querySelector('#results')
let limit=18
function imageTile(item,title,extra=''){
  return '<figure><a href="'+safe(item.href)+'" target="_blank" rel="noopener">'+
    '<img loading="lazy" src="'+safe(item.href)+'" alt="'+safe(title)+'"></a><figcaption>'+safe(title)+'</figcaption>'+extra+'</figure>'
}
function render(){
  const query=controls.query.value.trim().toLowerCase()
  const selected=images.filter(item=>
    (!query||[item.screen_id,item.title,item.routes].some(value=>String(value).toLowerCase().includes(query))) &&
    Object.keys(controls).filter(k=>k!=='query').every(k=>!controls[k].value||String(item[k])===controls[k].value))
  const groups=new Map()
  for(const item of selected){
    const key=[item.screen_id,item.language,item.theme,item.state,item.viewport].join('|')
    if(!groups.has(key))groups.set(key,[])
    groups.get(key).push(item)
  }
  const ranked=[...groups.values()].sort(([a],[b])=>{
    const rank=id=>preferred.includes(id)?preferred.indexOf(id):preferred.length
    return rank(a.screen_id)-rank(b.screen_id)||a.screen_id.localeCompare(b.screen_id)
  })
  document.querySelector('#total').textContent=ranked.length+' مجموعة عرض · '+selected.length+' صورة تصميم'
  result.innerHTML=ranked.slice(0,limit).map(items=>{
    const first=items[0]
    const past=baseline[first.screen_id]
    const fileLink=past?.type.startsWith('Historical device')?'لقطة هاتف سابقة':'دليل قبول سابق'
    const showHistory=!fixedLevel && !controls.level.value && first.language==='ar'&&first.viewport==='phone'
    const original=showHistory&&past?imageTile(past,fileLink,'<div class="evidence">'+safe(past.source)+'</div>'):
      showHistory&&items.some(row=>row.level===1)?'<div class="missing">خط الأساس من قراءة الشيفرة. راجع جدول المقارنة.</div>':''
    const comparisons=items.sort((a,b)=>a.level-b.level).map(row=>{
      const query=new URLSearchParams({screen:row.screen_id,level:row.level,language:row.language,theme:row.theme})
      const link=safe(dataElement.dataset.prototype+'?'+query.toString())
      return imageTile(row,'V'+row.level+' · '+row.title,'<a class="try" href="'+link+'">افتح النموذج</a>')
    }).join('')
    return '<article id="'+safe(first.screen_id)+'"><div class="line"><h2>'+safe(first.title)+'</h2>'+
      '<small>'+safe(first.screen_id)+' · '+safe(first.state)+' · '+safe(labels.scope[first.scope])+'</small></div>'+
      '<div class="shots">'+original+comparisons+'</div></article>'
  }).join('')+(ranked.length>limit?'<button id="more">عرض المزيد</button>':'')+
    (ranked.length ? '' : '<p class="missing">لا توجد صور مطابقة لهذه المرشحات.</p>')
  result.querySelector('#more')?.addEventListener('click',()=>{limit+=18;render()})
}
for(const element of Object.values(controls))element.addEventListener('input',()=>{limit=18;render()})
const initialId=decodeURIComponent(location.hash.slice(1))
if(initialId)controls.query.value=initialId
render()
