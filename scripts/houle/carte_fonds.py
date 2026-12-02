import sys, numpy as np, rasterio, matplotlib
matplotlib.use("Agg"); import matplotlib.pyplot as plt
from matplotlib.colors import LinearSegmentedColormap
tif,out,title=sys.argv[1],sys.argv[2],sys.argv[3]; spots=[s.split(":") for s in sys.argv[4].split(";")]
zmax=float(sys.argv[5]) if len(sys.argv)>5 else 60
r=rasterio.open(tif); a=r.read(1).astype(float); b=r.bounds
depth=np.where(a<0,-a,np.nan); land=a>=0
cm=LinearSegmentedColormap.from_list("fonds",["#e9f7f5","#8fd3d0","#3aa0b8","#1f5f8f","#0d2b4f","#071a33"])
fig,ax=plt.subplots(figsize=(7,9),dpi=150); fig.patch.set_facecolor("#0D1B22"); ax.set_facecolor("#0D1B22")
ext=[b.left,b.right,b.bottom,b.top]
im=ax.imshow(np.clip(depth,0,zmax),extent=ext,cmap=cm,vmin=0,vmax=zmax,interpolation="bilinear")
ax.imshow(np.where(land,1,np.nan),extent=ext,cmap=LinearSegmentedColormap.from_list("t",["#3b4a3f","#3b4a3f"]),interpolation="nearest")
yy=np.linspace(b.top,b.bottom,a.shape[0]); xx=np.linspace(b.left,b.right,a.shape[1])
lv=[5,10,20,30,40,50] if zmax<=60 else [10,20,50,100,200,500]
cs=ax.contour(xx,yy,np.nan_to_num(depth,nan=0),levels=lv,colors="white",linewidths=0.5,alpha=0.6)
ax.clabel(cs,fmt="%d m",fontsize=6,colors="white")
for n,la,lo in spots:
    la,lo=float(la),float(lo); ax.plot(lo,la,"o",color="#ff5a4e",ms=4,mec="white",mew=0.8)
    ax.text(lo+0.006,la,n,color="white",fontsize=8,fontweight="bold",va="center",bbox=dict(boxstyle="round,pad=0.2",fc="#0D1B22",ec="none",alpha=0.7))
ax.set_aspect(1/np.cos(np.radians((b.top+b.bottom)/2)))
ax.set_title(title,color="white",fontsize=12,pad=8); ax.tick_params(colors="#9fb3bd",labelsize=7)
for s in ax.spines.values(): s.set_color("#33454f")
c=fig.colorbar(im,ax=ax,fraction=0.035,pad=0.02); c.set_label("profondeur (m)",color="#9fb3bd",fontsize=8); c.ax.tick_params(colors="#9fb3bd",labelsize=7)
ax.text(0.01,0.005,"Fonds : EMODnet Bathymetry (environ 100 m par case)",transform=ax.transAxes,color="#9fb3bd",fontsize=6)
plt.savefig(out,bbox_inches="tight",facecolor=fig.get_facecolor())
