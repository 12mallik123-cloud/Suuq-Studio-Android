package com.suuqstudio.app;

import android.graphics.*;
import java.util.Locale;

/** Deterministic offline ad renderer: 5 visual families x 3 layouts = 15 template variants. */
public final class AdRenderer {
    public static final int CREAM=Color.rgb(247,242,233), SAND=Color.rgb(232,220,203),
            TERRACOTTA=Color.rgb(184,111,75), MOCHA=Color.rgb(89,72,61), INK=Color.rgb(41,37,33);
    public static Bitmap render(int width,int height, Bitmap product, String name, String price,
                                String offer, String contact, String language, int template) {
        Bitmap out=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(out);
        int family=template%5;
        int bg=family==0?INK:family==1?CREAM:family==2?SAND:family==3?MOCHA:Color.rgb(238,229,215);
        int fg=(family==0||family==3)?CREAM:INK;
        c.drawColor(bg);
        Paint p=new Paint(3);
        p.setColor(family%2==0?TERRACOTTA:MOCHA);
        c.drawCircle(width*.88f,height*.12f,width*.27f,p);
        p.setColor(fg); p.setAlpha(22); c.drawCircle(width*.08f,height*.72f,width*.3f,p); p.setAlpha(255);
        float pad=width*.075f;
        text(c, "SUUQ STUDIO", pad,height*.085f,width*.035f,fg,true);
        text(c, language.equals("Somali")?"TAYO & QURUX":language.equals("Arabic")?"أناقة وجودة":"MADE TO STAND OUT",
                pad,height*.13f,width*.022f,fg,false);
        float top=height*.19f, bottom=height*.70f;
        if(product!=null){
            RectF dst=new RectF(width*.12f,top,width*.88f,bottom);
            p.setColor(Color.WHITE); p.setAlpha(255);
            c.drawRoundRect(dst,width*.045f,width*.045f,p);
            Rect src=centerCrop(product,dst);
            c.save(); Path clip=new Path(); clip.addRoundRect(dst,width*.045f,width*.045f,Path.Direction.CW); c.clipPath(clip);
            p.setFilterBitmap(true); c.drawBitmap(product,src,dst,p); c.restore();
        } else {
            p.setColor(TERRACOTTA); c.drawRoundRect(width*.12f,top,width*.88f,bottom,width*.05f,width*.05f,p);
            text(c,"YOUR PRODUCT",width*.19f,height*.47f,width*.055f,CREAM,true);
        }
        String safe=(name==null||name.trim().isEmpty())?"Your product":name.trim();
        text(c,safe,pad,height*.77f,width*.052f,fg,true);
        if(offer!=null&&!offer.trim().isEmpty()) text(c,offer.trim(),pad,height*.815f,width*.027f,TERRACOTTA,true);
        if(price!=null&&!price.trim().isEmpty()) text(c,price.trim(),pad,height*.875f,width*.048f,fg,true);
        p.setColor(fg); p.setAlpha(90); c.drawRect(pad,height*.91f,width-pad,height*.912f,p); p.setAlpha(255);
        String cta=(contact==null||contact.trim().isEmpty())?"CONTACT US":contact.trim();
        text(c,cta,pad,height*.955f,width*.025f,fg,false);
        return out;
    }
    private static Rect centerCrop(Bitmap b,RectF d){
        float target=d.width()/d.height(), ratio=(float)b.getWidth()/b.getHeight();
        if(ratio>target){int w=(int)(b.getHeight()*target);int x=(b.getWidth()-w)/2;return new Rect(x,0,x+w,b.getHeight());}
        int h=(int)(b.getWidth()/target);int y=(b.getHeight()-h)/2;return new Rect(0,y,b.getWidth(),y+h);
    }
    private static void text(Canvas c,String s,float x,float y,float size,int color,boolean bold){
        Paint p=new Paint(3);p.setColor(color);p.setTextSize(size);p.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));
        p.setSubpixelText(true);p.setTextAlign(Paint.Align.LEFT);
        String t=s==null?"":s; while(p.measureText(t)>c.getWidth()-2*x && t.length()>4){p.setTextSize(p.getTextSize()*.92f);}
        c.drawText(t,x,y,p);
    }
}
