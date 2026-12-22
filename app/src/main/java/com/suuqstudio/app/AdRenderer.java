package com.suuqstudio.app;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextDirectionHeuristics;
import android.text.TextPaint;
import android.text.TextUtils;

/**
 * Offline ad renderer. Fifteen distinct compositions are produced from
 * five warm visual families and three layout treatments per family.
 */
public final class AdRenderer {
    public static final int CREAM=Color.rgb(247,242,233);
    public static final int SAND=Color.rgb(232,220,203);
    public static final int TERRACOTTA=Color.rgb(184,111,75);
    public static final int MOCHA=Color.rgb(89,72,61);
    public static final int INK=Color.rgb(41,37,33);
    private static final int GOLD=Color.rgb(215,181,141);
    private static final int SOFT_WHITE=Color.rgb(250,247,241);

    private AdRenderer() {}

    public static Bitmap render(int width, int height, Bitmap product, String name,
            String price, String offer, String contact, String language,
            String category, int template) {
        Bitmap out=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        Canvas c=new Canvas(out);
        int variant=template%15;
        if(variant<0)variant+=15;
        int family=variant/3;
        int composition=variant%3;
        int bg=backgroundFor(family);
        int fg=(family==0||family==3)?CREAM:INK;
        int accent=(family==3)?GOLD:TERRACOTTA;
        c.drawColor(bg);

        Paint shape=new Paint(Paint.ANTI_ALIAS_FLAG);
        drawDecoration(c,shape,width,height,fg,accent,composition);

        float pad=width*.075f;
        Layout.Alignment alignment=composition==1?Layout.Alignment.ALIGN_CENTER:
                composition==2?Layout.Alignment.ALIGN_OPPOSITE:Layout.Alignment.ALIGN_NORMAL;
        boolean rtl="Arabic".equals(language);

        drawBlock(c,"SUUQ STUDIO",pad,height*.045f,width-2*pad,width*.033f,
                fg,true,rtl,alignment,1);
        String tagline="Somali".equals(language)?"TAYO IYO QURUX":
                rtl?"أناقة وجودة":"LOCAL ADS, BEAUTIFULLY MADE";
        drawBlock(c,tagline,pad,height*.095f,width-2*pad,width*.021f,
                fg,false,rtl,alignment,1);

        String categoryLabel=localizedCategory(category,language);
        if(!categoryLabel.isEmpty()){
            drawBlock(c,categoryLabel,pad,height*.145f,width-2*pad,width*.022f,
                    accent,true,rtl,alignment,1);
        }

        float left=composition==1?width*.17f:composition==2?width*.08f:width*.12f;
        float right=composition==1?width*.83f:composition==2?width*.92f:width*.88f;
        float top=composition==1?height*.205f:composition==2?height*.225f:height*.205f;
        float bottom=composition==2?height*.665f:height*.695f;
        RectF dst=new RectF(left,top,right,bottom);
        shape.setColor(SOFT_WHITE);
        c.drawRoundRect(dst,width*.045f,width*.045f,shape);

        if(product!=null&&!product.isRecycled()){
            Rect src=centerCrop(product,dst);
            c.save();
            Path clip=new Path();
            clip.addRoundRect(dst,width*.045f,width*.045f,Path.Direction.CW);
            c.clipPath(clip);
            Paint imagePaint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
            c.drawBitmap(product,src,dst,imagePaint);
            c.restore();
        } else {
            String placeholder="Somali".equals(language)?"SAWIRKA ALAABTA":
                    rtl?"صورة المنتج":"YOUR PRODUCT PHOTO";
            drawBlock(c,placeholder,left+width*.035f,top+(bottom-top)*.42f,
                    dst.width()-width*.07f,width*.045f,MOCHA,true,rtl,
                    Layout.Alignment.ALIGN_CENTER,2);
        }

        float textTop=height*.735f;
        String productName=(name==null||name.trim().isEmpty())?
                ("Arabic".equals(language)?"اسم المنتج":"Somali".equals(language)?"Magaca alaabta":"Your product"):
                name.trim();
        drawBlock(c,productName,pad,textTop,width-2*pad,width*.052f,
                fg,true,rtl,alignment,2);

        if(offer!=null&&!offer.trim().isEmpty()){
            drawBlock(c,offer.trim(),pad,height*.815f,width-2*pad,width*.026f,
                    accent,true,rtl,alignment,2);
        }

        if(price!=null&&!price.trim().isEmpty()){
            float priceTop=height*.885f;
            if(composition==1){
                RectF pill=new RectF(width*.24f,priceTop-width*.036f,width*.76f,priceTop+height*.035f);
                shape.setColor(family==1||family==2||family==4?SAND:MOCHA);
                c.drawRoundRect(pill,width*.035f,width*.035f,shape);
                drawBlock(c,price.trim(),pill.left+width*.025f,priceTop-width*.012f,
                        pill.width()-width*.05f,width*.043f,fg,true,rtl,
                        Layout.Alignment.ALIGN_CENTER,1);
            } else {
                drawBlock(c,price.trim(),pad,priceTop,width-2*pad,width*.045f,
                        fg,true,rtl,alignment,1);
            }
        }

        shape.setColor(fg);
        shape.setAlpha(85);
        c.drawRect(pad,height*.935f,width-pad,height*.937f,shape);
        shape.setAlpha(255);
        String cta=(contact==null||contact.trim().isEmpty())?
                ("Arabic".equals(language)?"للطلب والاستفسار":"Somali".equals(language)?"DALBO HADDII AAD RABTO":"ORDER / CONTACT"):
                contact.trim();
        drawBlock(c,cta,pad,height*.947f,width-2*pad,width*.024f,
                fg,false,rtl,alignment,1);
        return out;
    }

    private static int backgroundFor(int family){
        switch(family){
            case 0:return INK;
            case 1:return CREAM;
            case 2:return SAND;
            case 3:return MOCHA;
            default:return Color.rgb(239,231,218);
        }
    }

    private static void drawDecoration(Canvas c,Paint p,int w,int h,int fg,int accent,int composition){
        if(composition==0){
            p.setColor(accent);
            c.drawCircle(w*.94f,h*.075f,w*.24f,p);
            p.setColor(fg);p.setAlpha(18);
            c.drawCircle(w*.03f,h*.80f,w*.26f,p);p.setAlpha(255);
        } else if(composition==1){
            p.setColor(accent);
            c.drawRoundRect(w*.04f,h*.035f,w*.075f,h*.965f,w*.02f,w*.02f,p);
            p.setColor(fg);p.setAlpha(24);
            c.drawCircle(w*.88f,h*.88f,w*.22f,p);p.setAlpha(255);
        } else {
            p.setColor(accent);
            Path corner=new Path();
            corner.moveTo(w*.68f,0);corner.lineTo(w,0);corner.lineTo(w,h*.20f);corner.close();
            c.drawPath(corner,p);
            p.setColor(fg);p.setAlpha(25);
            c.drawRect(0,h*.69f,w*.035f,h*.90f,p);p.setAlpha(255);
        }
    }

    private static String localizedCategory(String category,String language){
        if(category==null)return "";
        int index;
        if("Fashion".equals(category))index=0;
        else if("Perfume & Beauty".equals(category))index=1;
        else if("Food".equals(category))index=2;
        else if("Electronics".equals(category))index=3;
        else index=4;
        String[][] labels={
            {"FASHION","BEAUTY & PERFUME","FOOD","ELECTRONICS","GENERAL"},
            {"DHAR","CARFIS & QURUX","CUNTO","ELEKTAROONIG","GUUD"},
            {"أزياء","عطور وجمال","طعام","إلكترونيات","عام"}
        };
        int lang="Somali".equals(language)?1:"Arabic".equals(language)?2:0;
        return labels[lang][index];
    }

    private static int drawBlock(Canvas canvas,String value,float x,float top,float width,
            float size,int color,boolean bold,boolean rtl,Layout.Alignment alignment,int maxLines){
        String text=value==null?"":value.trim();
        if(text.isEmpty())return 0;
        TextPaint paint=new TextPaint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTypeface(Typeface.create("sans-serif",bold?Typeface.BOLD:Typeface.NORMAL));
        StaticLayout layout=StaticLayout.Builder.obtain(text,0,text.length(),paint,
                Math.max(1,(int)width))
                .setAlignment(alignment)
                .setTextDirection(rtl?TextDirectionHeuristics.RTL:TextDirectionHeuristics.LTR)
                .setIncludePad(false)
                .setMaxLines(maxLines)
                .setEllipsize(TextUtils.TruncateAt.END)
                .setLineSpacing(0f,1.0f)
                .build();
        canvas.save();
        canvas.translate(x,top);
        layout.draw(canvas);
        canvas.restore();
        return layout.getHeight();
    }

    private static Rect centerCrop(Bitmap bitmap,RectF destination){
        float target=destination.width()/destination.height();
        float ratio=(float)bitmap.getWidth()/bitmap.getHeight();
        if(ratio>target){
            int cropWidth=Math.max(1,(int)(bitmap.getHeight()*target));
            int x=(bitmap.getWidth()-cropWidth)/2;
            return new Rect(x,0,x+cropWidth,bitmap.getHeight());
        }
        int cropHeight=Math.max(1,(int)(bitmap.getWidth()/target));
        int y=(bitmap.getHeight()-cropHeight)/2;
        return new Rect(0,y,bitmap.getWidth(),y+cropHeight);
    }
}
