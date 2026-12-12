// Phụ trách: Trịnh Quốc Anh. Biểu đồ SVG cục bộ; số liệu lấy từ bảng do Servlet cấp.
(() => {
 const root=document.querySelector('[data-reports]'); if(!root)return;
 const ns='http://www.w3.org/2000/svg', colors=['#b59859','#5e8290','#5d8062','#bd7663'];
 const money=n=>new Intl.NumberFormat('vi-VN',{maximumFractionDigits:0}).format(n)+' ₫';
 function el(tag,attrs={},text){const n=document.createElementNS(ns,tag);for(const [k,v]of Object.entries(attrs))n.setAttribute(k,v);if(text!==undefined)n.textContent=text;return n;}
 // Lab 6: các dòng ngày được JSP xuất từ Revenue Entity, không tự tạo số liệu.
 function drawRevenueByDay() {
   const dailyHost = root.querySelector('[data-revenue-chart]');
   const rows = root.querySelectorAll('[data-revenue-day]');
   if (rows.length === 0) {
     const note = document.createElement('p');
     note.className = 'empty-state';
     note.textContent = 'Chưa có doanh thu bán xe trong kỳ.';
     dailyHost.append(note);
     return;
   }
   let maximum = 0;
   for (let i = 0; i < rows.length; i++) {
     maximum = Math.max(maximum, Number(rows[i].dataset.revenue));
   }
   const chartWidth = Math.max(600, rows.length * 46 + 90);
   const chartHeight = 280;
   const leftMargin = 76;
   const chartTop = 26;
   const baseLine = 235;
   const step = (chartWidth - leftMargin - 20) / rows.length;
   const divisor = maximum >= 1e9 ? 1e9 : maximum >= 1e6 ? 1e6 : 1;
   const unitName = divisor === 1e9 ? 'Tỷ đồng' : divisor === 1e6 ? 'Triệu đồng' : 'Đồng';
   const dailySvg = el('svg', {viewBox: `0 0 ${chartWidth} ${chartHeight}`, role: 'img', 'aria-label': 'Doanh thu hóa đơn hoàn tất theo ngày', style: `min-width:${chartWidth}px`});
   dailySvg.append(el('text', {x: 6, y: 15, class: 'axis-unit'}, unitName));
   for (let tick = 0; tick <= 4; tick++) {
     const y = baseLine - (baseLine - chartTop) * tick / 4;
     dailySvg.append(el('line', {x1: leftMargin, y1: y, x2: chartWidth - 12, y2: y, class: 'chart-grid'}));
     const value = maximum * tick / 4 / divisor;
     dailySvg.append(el('text', {x: leftMargin - 12, y: y + 4, 'text-anchor': 'end', class: 'axis-label'}, new Intl.NumberFormat('vi-VN', {maximumFractionDigits: 1}).format(value)));
   }
   for (let i = 0; i < rows.length; i++) {
     const row = rows[i];
     const date = row.dataset.date;
     const revenue = Number(row.dataset.revenue);
     const x = leftMargin + i * step + step / 2;
     const barHeight = maximum > 0 ? (baseLine - chartTop) * revenue / maximum : 0;
     const label = date.slice(8, 10) + '/' + date.slice(5, 7);
     const rect = el('rect', {x: x - 13, y: baseLine - barHeight, width: 26, height: barHeight, rx: 3, fill: '#b59859', tabindex: '0', 'aria-label': `${date}: ${row.dataset.bills} hóa đơn, ${money(revenue)}`});
     rect.append(el('title', {}, `${date}: ${row.dataset.bills} hóa đơn · ${money(revenue)}`));
     dailySvg.append(rect);
     dailySvg.append(el('text', {x: x, y: baseLine + 24, 'text-anchor': 'middle', class: 'axis-label'}, label));
   }
   dailyHost.append(dailySvg);
 }
 drawRevenueByDay();
 const data=[...root.querySelectorAll('[data-bar-month]')].map(n=>({label:n.dataset.label,collected:Number(n.dataset.collected),refunded:Number(n.dataset.refunded)}));
 const host=root.querySelector('[data-bar-chart]'), width=Math.max(560,data.length*42+75),height=290,left=64,top=30,bottom=50;
 const raw=Math.max(1,...data.flatMap(x=>[x.collected,x.refunded])),power=10**Math.floor(Math.log10(raw)),max=Math.ceil(raw/power/4)*power*4;
 const unit=raw>=1e9?1e9:raw>=1e6?1e6:1,unitName=unit===1e9?'Tỷ đồng':unit===1e6?'Triệu đồng':'Đồng';
 const svg=el('svg',{viewBox:`0 0 ${width} ${height}`,role:'img','aria-label':'Thực thu và tiền đã hoàn theo từng tháng',style:`min-width:${width}px`});
 svg.append(el('text',{x:6,y:15,class:'axis-unit'},unitName));
 for(let tick=0;tick<=4;tick++){const value=max*tick/4,y=height-bottom-(height-top-bottom)*tick/4;svg.append(el('line',{x1:left,y1:y,x2:width-12,y2:y,class:'chart-grid'}));svg.append(el('text',{x:left-12,y:y+4,'text-anchor':'end',class:'axis-label'},new Intl.NumberFormat('vi-VN',{maximumFractionDigits:1}).format(value/unit)));}
 const groupWidth=(width-left-16)/Math.max(1,data.length),barWidth=Math.min(20,groupWidth*.27);
 data.forEach((row,i)=>{const x=left+i*groupWidth+groupWidth/2,g=el('g',{tabindex:'0','aria-label':`${row.label}: thu ${money(row.collected)}, hoàn ${money(row.refunded)}`});g.append(el('title',{},`${row.label} · Thực thu ${money(row.collected)} · Hoàn ${money(row.refunded)}`));for(const [key,offset,color]of [['collected',-barWidth-2,'#b59859'],['refunded',2,'#bd7663']]){const h=(height-top-bottom)*row[key]/max;g.append(el('rect',{x:x+offset,y:height-bottom-h,width:barWidth,height:Math.max(0,h),rx:3,fill:color}));}svg.append(g);svg.append(el('text',{x,y:height-bottom+23,'text-anchor':'middle',class:'axis-label'},row.label.slice(0,2)+'/'+row.label.slice(-2)));});host.append(svg);
 const items=[...root.querySelectorAll('[data-donut-item]')],total=items.reduce((sum,n)=>sum+Number(n.dataset.value),0),donut=el('svg',{viewBox:'0 0 220 220',role:'img','aria-label':total?`Cơ cấu ${total} hóa đơn`:'Chưa có hóa đơn trong kỳ'}),circ=2*Math.PI*76;
 donut.append(el('circle',{cx:110,cy:110,r:76,fill:'none',stroke:'#eee8dd','stroke-width':26}));let offset=0;
 items.forEach((n,i)=>{const value=Number(n.dataset.value),fraction=total?value/total:0;n.querySelector('[data-percent]').textContent=total?new Intl.NumberFormat('vi-VN',{style:'percent',maximumFractionDigits:0}).format(fraction):'0%';if(value>0){const ring=el('circle',{cx:110,cy:110,r:76,fill:'none',stroke:colors[i],'stroke-width':26,'stroke-dasharray':`${fraction*circ} ${circ}`,'stroke-dashoffset':-offset,transform:'rotate(-90 110 110)',tabindex:0,'aria-label':`${n.dataset.label}: ${value}`});ring.append(el('title',{},`${n.dataset.label}: ${value} hóa đơn`));donut.append(ring);offset+=fraction*circ;}});
 donut.append(el('text',{x:110,y:110,'text-anchor':'middle',class:'donut-total'},String(total)));donut.append(el('text',{x:110,y:133,'text-anchor':'middle',class:'donut-caption'},total?'hóa đơn':'Chưa có đơn'));root.querySelector('[data-donut-chart]').append(donut);
 const form=root.querySelector('[data-report-filter]');root.querySelectorAll('[data-period]').forEach(button=>button.addEventListener('click',()=>{const today=root.dataset.today,date=new Date(today+'T12:00:00'),end=today;let start;if(button.dataset.period==='year')start=today.slice(0,4)+'-01-01';else if(button.dataset.period==='month')start=today.slice(0,7)+'-01';else{date.setDate(date.getDate()-29);start=[date.getFullYear(),String(date.getMonth()+1).padStart(2,'0'),String(date.getDate()).padStart(2,'0')].join('-');}form.elements.from.value=start;form.elements.to.value=end;form.requestSubmit();}));
})();
