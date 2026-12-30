# Le surfeur dans la palette de l'estampe : noir pur -> indigo lave, trait adouci, grain de papier. Images 800x500.
import numpy as np,sys,glob,re
from PIL import Image,ImageDraw,ImageFilter
K=800/1248
P=[(746,578),(765,576),(800,582),(812,574),(816,540),(828,538),(842,545),(842,568),(858,580),(866,612),(912,656),(914,664),(909,680),(884,682),(858,670),(857,752),(850,755),(832,748),(830,760),(800,757),(800,750),(812,742),(812,700),(805,650),(804,672),(788,668),(790,645),(770,625)]
def surfeur(im):
    a=np.array(im.convert('RGBA')).astype(float);c=a[...,:3]
    m=Image.new('L',(3200,2000),0);ImageDraw.Draw(m).polygon([(x*K*4,y*K*4) for x,y in P],fill=255)
    m=np.array(m.resize((800,500),3).filter(ImageFilter.GaussianBlur(.8)))/255.
    r=np.random.default_rng(5);lav=np.array(Image.fromarray((r.random((56,90))*255).astype('uint8')).resize((800,500),3))/255-.5
    l=c@[.3,.59,.11];s=np.clip((170-l)/120,0,1);s=s*s*(3-2*s)
    peau=np.clip((c[...,0]-c[...,2]-22)/25,0,1)
    tete=np.clip((364-np.arange(500))/4,0,1)[:,None,None];ind=(np.array([32,58,80.])*(1-tete)+np.array([62,50,44.])*tete)*(1+.45*lav[...,None])
    n=ind+c*(1-ind/255)
    f=(m*s*(1-.75*peau))[...,None];c=c*(1-f)+n*f
    c+=(r.normal(0,1.8,(500,800))*m)[...,None]
    a[...,:3]=c.clip(0,255);return Image.fromarray(a.round().astype('uint8'),'RGBA')
