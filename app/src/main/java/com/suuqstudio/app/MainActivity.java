package com.suuqstudio.app;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.io.*;

public class MainActivity extends Activity {
    private int cream=0xFFF7F2E9, terracotta=0xFFB86F4B, ink=0xFF292521, mocha=0xFF59483D;
    private Bitmap product, preview;
    private ImageView previewView;
    private EditText name, price, offer, contact;
    private Spinner category, language, format, template;
    private TextView status;
    private final String[] templates={
        "01 · Ink / Editorial","02 · Ink / Centered","03 · Ink / Split",
        "04 · Cream / Editorial","05 · Cream / Centered","06 · Cream / Split",
        "07 · Sand / Editorial","08 · Sand / Centered","09 · Sand / Split",
        "10 · Mocha / Editorial","11 · Mocha / Centered","12 · Mocha / Split",
        "13 · Soft / Editorial","14 · Soft / Centered","15 · Soft / Split"
    };

    @Override public void onCreate(Bundle state){super.onCreate(state);buildUi();}

    private GradientDrawable shape(int color,int radius){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;
    }
    private TextView label(String s,int size,int color){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;
    }
    private LinearLayout column(){
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(22,16,22,26);l.setBackgroundColor(cream);return l;
    }
    private void buildUi(){
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=column();scroll.addView(root);
        TextView brand=label("suuq studio",30,ink);brand.setTypeface(null,1);root.addView(brand);
        root.addView(label("Create beautiful ads, in a few taps.",14,mocha));
        TextView section=label("Your product",20,ink);section.setTypeface(null,1);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=26;root.addView(section,sp);

        Button pick=button("＋  Add product photo",true);root.addView(pick);
        pick.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");
            startActivityForResult(i,21);
        });

        name=field("Product name");price=field("Price (e.g. $15)");
        offer=field("Offer or short message");contact=field("WhatsApp / contact");
        root.addView(name);root.addView(price);root.addView(offer);root.addView(contact);

        root.addView(label("Category",14,mocha));
        category=spinner(new String[]{"Fashion","Perfume & Beauty","Food","Electronics","General"});
        root.addView(category);
        root.addView(label("Language",14,mocha));
        language=spinner(new String[]{"Somali","English","Arabic"});root.addView(language);
        root.addView(label("Format",14,mocha));
        format=spinner(new String[]{"Story / Reel · 9:16","Instagram · 4:5","Square · 1:1"});
        root.addView(format);
        root.addView(label("Choose a template",14,mocha));
        template=spinner(templates);root.addView(template);

        Button generate=button("Create my ad",true);
        LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-1,58);
        gp.topMargin=18;root.addView(generate,gp);

        previewView=new ImageView(this);previewView.setAdjustViewBounds(true);
        previewView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewView.setBackground(shape(0xFFE8DCCB,22));
        LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,620);
        pp.topMargin=18;root.addView(previewView,pp);
        status=label("Your finished design will appear here.",13,mocha);root.addView(status);

        Button save=button("Save PNG",true);root.addView(save);save.setOnClickListener(v->saveImage());
        Button share=button("Share design",false);root.addView(share);share.setOnClickListener(v->shareImage());
        generate.setOnClickListener(v->generate());
        setContentView(scroll);
    }
    private EditText field(String hint){
        EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(15);
        e.setHint(hint);e.setTextColor(ink);e.setHintTextColor(0xFF9B8D80);
        e.setPadding(15,5,15,5);e.setBackground(shape(0xFFFFFFFF,16));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,54);p.topMargin=9;
        e.setLayoutParams(p);return e;
    }
    private Spinner spinner(String[] values){
        Spinner s=new Spinner(this);
        ArrayAdapter<String>a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,values);
        s.setAdapter(a);return s;
    }
    private Button button(String text,boolean primary){
        Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextSize(15);
        b.setTextColor(primary?0xFFFFFFFF:mocha);
        b.setBackground(shape(primary?terracotta:0xFFE8DCCB,18));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,54);
        p.topMargin=12;b.setLayoutParams(p);return b;
    }
    private void generate(){
        int w=1080,h=1920;int f=format.getSelectedItemPosition();
        if(f==1)h=1350;
        if(f==2)h=1080;
        preview=AdRenderer.render(w,h,product,name.getText().toString(),
                price.getText().toString(),offer.getText().toString(),
                contact.getText().toString(),language.getSelectedItem().toString(),
                category.getSelectedItem().toString(),template.getSelectedItemPosition());
        previewView.setImageBitmap(preview);
        status.setText("Ad ready · "+w+" × "+h+" · Export to save or share.");
    }
    private void saveImage(){
        if(Build.VERSION.SDK_INT<29 &&
                checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)!=
                android.content.pm.PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE},41);
            return;
        }
        if(preview==null){generate();if(preview==null)return;}
        try{
            String filename="SuuqStudio_"+System.currentTimeMillis()+".png";
            android.content.ContentValues v=new android.content.ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME,filename);
            v.put(MediaStore.Images.Media.MIME_TYPE,"image/png");
            if(Build.VERSION.SDK_INT>=29){
                v.put(MediaStore.Images.Media.RELATIVE_PATH,"Pictures/Suuq Studio");
            }else{
                File folder=new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_PICTURES),"Suuq Studio");
                if(!folder.exists()&&!folder.mkdirs())throw new IOException("Could not create Pictures/Suuq Studio");
                v.put(MediaStore.Images.Media.DATA,new File(folder,filename).getAbsolutePath());
            }
            Uri uri=getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,v);
            if(uri==null)throw new IOException("Could not create image");
            try(OutputStream out=getContentResolver().openOutputStream(uri)){
                if(out==null)throw new IOException("Could not open image output");
                preview.compress(Bitmap.CompressFormat.PNG,100,out);
            }
            status.setText("Saved to Pictures / Suuq Studio");
            Toast.makeText(this,"Ad saved to your gallery",Toast.LENGTH_LONG).show();
        }catch(Exception e){status.setText("Export failed: "+e.getMessage());}
    }
    private void shareImage(){
        if(preview==null){generate();if(preview==null)return;}
        try{
            File f=new File(getCacheDir(),"shared_ad.png");
            try(FileOutputStream o=new FileOutputStream(f)){
                preview.compress(Bitmap.CompressFormat.PNG,100,o);
            }
            Uri u=androidx.core.content.FileProvider.getUriForFile(
                    this,getPackageName()+".provider",f);
            Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM,u);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i,"Share your ad"));
        }catch(Exception e){status.setText("Share failed: "+e.getMessage());}
    }

    private Bitmap decodeScaledBitmap(Uri uri) throws IOException {
        BitmapFactory.Options bounds=new BitmapFactory.Options();
        bounds.inJustDecodeBounds=true;
        try(InputStream in=getContentResolver().openInputStream(uri)){
            if(in==null)throw new IOException("Could not open selected photo");
            BitmapFactory.decodeStream(in,null,bounds);
        }
        if(bounds.outWidth<=0||bounds.outHeight<=0)throw new IOException("Unsupported image");
        int sample=1;
        while(bounds.outWidth/sample>2400||bounds.outHeight/sample>2400)sample*=2;
        BitmapFactory.Options options=new BitmapFactory.Options();
        options.inSampleSize=sample;
        options.inPreferredConfig=Bitmap.Config.ARGB_8888;
        try(InputStream in=getContentResolver().openInputStream(uri)){
            if(in==null)throw new IOException("Could not reopen selected photo");
            Bitmap bitmap=BitmapFactory.decodeStream(in,null,options);
            if(bitmap==null)throw new IOException("Could not decode selected photo");
            return bitmap;
        }
    }

    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==41){
            if(grantResults.length>0 && grantResults[0]==android.content.pm.PackageManager.PERMISSION_GRANTED){
                saveImage();
            }else if(status!=null){
                status.setText("Storage permission is required to save the ad on this Android version.");
            }
        }
    }

    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==21&&result==RESULT_OK&&data!=null&&data.getData()!=null){
            try{
                Bitmap selected=decodeScaledBitmap(data.getData());
                if(product!=null&&!product.isRecycled())product.recycle();
                product=selected;
                status.setText("Product photo selected. Create your ad to preview it.");
                Toast.makeText(this,"Product photo added",Toast.LENGTH_SHORT).show();
            }catch(Exception e){status.setText("Could not read photo: "+e.getMessage());}
        }
    }
}
