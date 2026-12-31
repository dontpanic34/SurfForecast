const {chromium}=require("playwright"),fs=require("fs");
const u="data:image/png;base64,"+fs.readFileSync("planche5.png").toString("base64");
const S=(b,z=23)=>`<svg width=${z} height=${z} viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round">${b}</svg>`;
const gear='<circle cx="12" cy="12" r="3.200"/><path d="M10.300 3h3.400l.5 2.400 1.700.700 2.100-1.300 2.400 2.400-1.300 2.100.7 1.700 2.400.5v3.400l-2.400.5-.7 1.700 1.300 2.100-2.400 2.400-2.100-1.300-1.700.7-.5 2.400h-3.400l-.5-2.400-1.700-.7-2.100 1.300-2.400-2.400 1.300-2.100-.7-1.700L1.800 13.700v-3.400l2.4-.5.7-1.700-1.300-2.100L6 3.600l2.100 1.300 1.700-.7z" transform="translate(.2 0)"/>';
const where='<path d="M17 2.500a3.800 3.800 0 0 1 3.800 3.800c0 2.700-3.800 6.200-3.800 6.200s-3.800-3.500-3.800-6.200A3.800 3.800 0 0 1 17 2.500z"/><circle cx="17" cy="6.300" r="1.200"/><path d="M2 16c1.500-4 5-7 9-6-2.500.5-3 3.500-.5 4.500s4.500 1.500 7 .5M2 19.500c2-1.500 3.500-1.500 5.500 0s3.500 1.500 5.500 0 3.500-1.500 5.500 0 2.500 1 3.500.5"/>';
const note='<rect x="4" y="3" width="14" height="18" rx="2"/><path d="M2.500 7h3M2.500 12h3M2.500 17h3M8 7.500h6M8 11h4"/><path d="M11 18l1-3 8-8 2 2-8 8z" fill="#10222d"/>';
const theme='<path d="M13 3a9 9 0 0 1 0 18zM13 3c0 5 1 9 6 11M13 7a5 5 0 0 0 0 10M2.500 12h2.500M4.500 5.500l2 2M4.500 18.500l2-2"/>';
const loupe='<circle cx="10" cy="10" r="6.500"/><path d="M15 15l6 6"/>';
const refresh='<path d="M20 12a8 8 0 1 1-2.500-5.800M20 3v4.500h-4.500"/>';
const full='<path d="M4 9V4h5M15 4h5v5M20 15v5h-5M9 20H4v-5M4 4l5 5M20 4l-5 5M20 20l-5-5M4 20l5-5"/>';
const at=(x,y,w,h,bg,c,r=0)=>`<div style="position:absolute;left:${x-w/2}px;top:${y-h/2}px;width:${w}px;height:${h}px;border-radius:${r}px;background:${bg};display:flex;align-items:center;justify-content:center">${c}</div>`;
const html=`<body style="margin:0;width:400px;height:893px;position:relative;overflow:hidden"><div style="position:absolute;inset:0;background:url(${u}) 0 0/400px 893px"></div>`
+at(369,133,30,23,"#10222d",S(gear))+at(369,170,34,23,"#10222d",S(where,25))+at(369,205,30,23,"#10222d",S(note))+at(369,242,30,22,"#10222d",S(theme))
+at(29,84,30,30,"#08131a",S(loupe))+at(283,243,30,30,"#0a0d12",S(refresh),15)+at(321,243,30,30,"#0a0d12",S(full),15)
+at(78,135.500,13,12,"#0b1016",`<svg width=13 height=13 viewBox="0 0 24 24" fill="none" stroke="#fff" stroke-width="2.600" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9.500l6 6 6-6"/></svg>`);
(async()=>{const b=await chromium.launch(),p=await b.newPage({deviceScaleFactor:2,viewport:{width:400,height:893}});await p.setContent(html);await p.screenshot({path:"icones.png"});await b.close()})();
