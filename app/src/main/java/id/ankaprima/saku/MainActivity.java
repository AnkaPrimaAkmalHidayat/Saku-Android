package id.ankaprima.saku;

import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.text.TextUtils;
import android.text.format.DateUtils;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public final class MainActivity extends Screen {
    private ArrayList<Note> all=new ArrayList<>(), shown=new ArrayList<>();
    private final TextView[] tabs=new TextView[3];
    private int mode;
    private boolean trash;
    private TextView heading,emptyTitle,emptyInfo;
    private LinearLayout filters,footer,widgetLink;
    private ImageView bin,clear;
    private EditText search;
    private ListView feed;
    private final BaseAdapter cards=new BaseAdapter(){
        public int getCount(){return shown.size();}
        public Note getItem(int i){return shown.get(i);}
        public long getItemId(int i){return getItem(i).id;}
        public View getView(int i,View old,ViewGroup parent){return card(getItem(i));}
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if(state!=null) {
            mode=state.getInt("mode");
            trash=state.getBoolean("trash");
        }
        LinearLayout header=row();
        header.setPadding(dp(20),dp(12),dp(8),dp(10));
        ImageView logo=icon(R.drawable.brand,0);
        logo.setBackground(paper(VIOLET,12));
        pad(logo,4,4);
        header.addView(logo,dp(36),dp(36));
        gap(header,10);
        heading=text("Saku",29,INK,true);
        heading.setLetterSpacing(-.035f);
        flex(header,heading);
        button(header,R.drawable.ic_widget,"Pasang widget",v->widget());
        bin=button(header,R.drawable.ic_trash,"Sampah",v->toggleTrash());
        root.addView(header,FILL,WRAP);

        LinearLayout bar=row();
        bar.setBackground(paper(0xffeeecf1,17));
        bar.setPadding(dp(15),0,0,0);
        bar.addView(icon(R.drawable.ic_search,MUTED),dp(21),dp(21));
        gap(bar,10);
        search=field("Cari catatan",16,true);
        search.setMinimumHeight(dp(48));
        search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        search.setOnEditorActionListener((v,id,e)->{hideKeyboard();return true;});
        flex(bar,search);
        clear=button(bar,R.drawable.ic_close,"Kosongkan pencarian",v->search.setText(""));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(FILL,WRAP);
        p.setMargins(dp(18),0,dp(18),dp(6));
        root.addView(bar,p);

        filters=row();
        pad(filters,18,3);
        String[] labels={"Semua","Disematkan","Daftar"};
        for(int i=0;i<3;i++) {
            final int index=i;
            TextView t=tabs[i]=text(labels[i],14,INK,true);
            t.setGravity(Gravity.CENTER);
            t.setMinimumHeight(dp(42));
            pad(t,13,7);
            t.setOnClickListener(v->{mode=index;filter();feed.setSelection(0);});
            filters.addView(t);
            gap(filters,5);
        }
        HorizontalScrollView strip=new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        strip.addView(filters);
        root.addView(strip,FILL,WRAP);

        FrameLayout content=new FrameLayout(this);
        flex(root,content);
        feed=new ListView(this);
        feed.setDivider(null);
        feed.setVerticalScrollBarEnabled(false);
        pad(feed,18,8);
        feed.setClipToPadding(false);
        feed.setAdapter(cards);
        content.addView(feed,FILL,FILL);
        ScrollView empty=new ScrollView(this);
        empty.setFillViewport(true);
        LinearLayout center=column();
        center.setGravity(Gravity.CENTER);
        pad(center,24,12);
        center.addView(new PaperArt(),dp(163),dp(126));
        gap(center,12);
        emptyTitle=text("",22,INK,true);
        emptyTitle.setGravity(Gravity.CENTER);
        center.addView(emptyTitle);
        gap(center,9);
        emptyInfo=text("",15,MUTED,false);
        emptyInfo.setGravity(Gravity.CENTER);
        emptyInfo.setLineSpacing(0,1.15f);
        center.addView(emptyInfo);
        gap(center,10);
        widgetLink=pill("Pasang widget",R.drawable.ic_widget,0,VIOLET,v->widget());
        center.addView(widgetLink,WRAP,WRAP);
        empty.addView(center,FILL,WRAP);
        content.addView(empty,FILL,FILL);
        feed.setEmptyView(empty);

        footer=row();
        pad(footer,18,14);
        flex(footer,pill("Catatan",R.drawable.ic_pen,VIOLET,WHITE,v->open(0,false)));
        gap(footer,10);
        flex(footer,pill("Daftar",R.drawable.ic_list,PALE,INK,v->open(0,true)));
        root.addView(footer,FILL,WRAP);
        watch(search,s->filter());
        if(state!=null) search.setText(state.getString("query",""));
    }

    @Override public void onSaveInstanceState(Bundle b) {
        b.putBoolean("trash",trash);
        b.putInt("mode",mode);
        b.putString("query",search.getText().toString());
        super.onSaveInstanceState(b);
    }
    @Override public void onResume() { super.onResume(); reload(); }
    private void reload() {
        all=db.all(trash);
        heading.setText(trash?"Sampah":"Saku");
        bin.setImageResource(trash?R.drawable.ic_back:R.drawable.ic_trash);
        bin.setContentDescription(trash?"Kembali":"Sampah");
        bin.setTooltipText(bin.getContentDescription());
        footer.setVisibility(trash?View.GONE:View.VISIBLE);
        filters.setVisibility(trash?View.GONE:View.VISIBLE);
        filter();
    }
    private void filter() {
        String q=search.getText().toString();
        widgetLink.setVisibility(!trash && mode==0 && q.trim().isEmpty()?View.VISIBLE:View.GONE);
        clear.setVisibility(q.isEmpty()?View.INVISIBLE:View.VISIBLE);
        for(int i=0;i<3;i++){
            tabs[i].setSelected(i==mode);
            tabs[i].setBackground(paper(i==mode?INK:0,22));
            tabs[i].setTextColor(i==mode?WHITE:MUTED);
        }
        shown.clear();
        for(Note n:all) if((trash||mode==0||mode==1&&n.pinned||mode==2&&n.list)&&n.matches(q)) shown.add(n);
        if(!q.trim().isEmpty()) empty("Tidak ada hasil","Coba kata lain atau ubah filter.");
        else if(trash) empty("Sampah kosong","Catatan yang kamu hapus akan muncul di sini.");
        else if(mode==1) empty("Belum ada sematan","Ketuk ikon pin pada catatan agar selalu tampil di atas.");
        else if(mode==2) empty("Belum ada daftar","Ketuk Daftar untuk membuat daftar centang.");
        else empty("Apa yang terlintas?","Ketuk Catatan untuk menulis ide pertama,\natau Daftar untuk mencatat tugas.");
        cards.notifyDataSetChanged();
    }
    private void empty(String title,String info) {emptyTitle.setText(title);emptyInfo.setText(info);}
    private void hideKeyboard(){
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(search.getWindowToken(),0);
        root.requestFocus();
    }
    private void toggleTrash(){
        hideKeyboard();
        trash=!trash;
        mode=0;
        search.setText("");
        reload();
    }
    @Override public void onBackPressed(){
        if(!search.getText().toString().isEmpty()) search.setText("");
        else if(trash) toggleTrash();
        else if(mode!=0) {mode=0;filter();}
        else super.onBackPressed();
    }

    private void open(long id,boolean list) {
        hideKeyboard();
        if(id==0){mode=0; search.setText("");}
        startActivity(new Intent(this,EditorActivity.class).putExtra("id",id).putExtra("list",list));
    }
    private View card(Note n) {
        LinearLayout wrap=column(),card=column(),top=row();
        wrap.setPadding(0,0,0,dp(12));
        wrap.addView(card,FILL,WRAP);
        action(card,PAPERS[n.color],22,v->{if(trash) recover(n); else open(n.id,n.list);});
        card.setPadding(dp(18),dp(8),dp(10),dp(14));
        TextView title=text(n.label(),19,INK,true);
        title.setMaxLines(2);
        title.setEllipsize(TextUtils.TruncateAt.END);
        flex(top,title);
        if(trash) button(top,R.drawable.ic_restore,"Pulihkan",v->recover(n));
        else {
            ImageView pin=button(top,R.drawable.ic_pin,n.pinned?"Lepas sematan":"Sematkan",v->{
                n.pinned=!n.pinned;db.save(n);reload();feed.setSelection(0);
            });
            pin.setColorFilter(n.pinned?VIOLET:0x805d5869);
            pin.setRotation(n.pinned?0:32);
            if(n.pinned) pin.setBackground(paper(0x19a287ff,24));
        }
        card.addView(top,FILL,WRAP);
        if(n.list) {
            int done=0;
            for(int i=0;i<n.items.size();i++){
                Note.Item item=n.items.get(i);
                if(item.done) done++;
                if(i>=3) continue;
                LinearLayout line=row();
                line.addView(icon(item.done?R.drawable.ic_checked:R.drawable.ic_box,item.done?VIOLET:MUTED),dp(20),dp(20));
                gap(line,9);
                TextView label=text(item.text,16,item.done?MUTED:INK,false);
                label.setSingleLine(true);
                label.setEllipsize(TextUtils.TruncateAt.END);
                if(item.done) label.setPaintFlags(label.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG);
                flex(line,label);
                line.setMinimumHeight(dp(42));
                if(!trash) action(line,0,10,v->{item.done=!item.done;db.save(n);reload();});
                card.addView(line,FILL,WRAP);
            }
            if(!n.items.isEmpty()){
                gap(card,6);
                ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
                progress.setMax(n.items.size());progress.setProgress(done);
                card.addView(progress,FILL,dp(8));
            }
            meta(card,n,done+" dari "+n.items.size()+" selesai");
        } else {
            String preview=n.preview();
            if(!preview.isEmpty()){
                TextView content=text(preview,16,0xff494359,false);
                content.setMaxLines(4);
                content.setEllipsize(TextUtils.TruncateAt.END);
                content.setLineSpacing(0,1.15f);
                card.addView(content,FILL,WRAP);
            }
            meta(card,n,n.pinned?"Disematkan":"");
        }
        return wrap;
    }
    private void meta(LinearLayout card,Note n,String info) {
        gap(card,10);
        String date=DateUtils.formatDateTime(this,n.updated,DateUtils.isToday(n.updated)?
            DateUtils.FORMAT_SHOW_TIME:DateUtils.FORMAT_SHOW_DATE|DateUtils.FORMAT_ABBREV_MONTH);
        card.addView(text((info.isEmpty()?"":info+"   ·   ")+date,12,MUTED,false));
    }
    private void recover(Note n) {
        new AlertDialog.Builder(this).setTitle("Catatan di Sampah").setMessage(n.shareText())
            .setPositiveButton("Pulihkan",(d,i)->{n.trashed=false;db.save(n);reload();tell("Catatan dipulihkan");})
            .setNegativeButton("Batal",null)
            .setNeutralButton("Hapus permanen",(d,i)->new AlertDialog.Builder(this)
                .setTitle("Hapus selamanya?").setMessage("Catatan ini tidak bisa dipulihkan.")
                .setNegativeButton("Batal",null).setPositiveButton("Hapus",(a,b)->{db.erase(n.id);reload();}).show()).show();
    }
    private void widget(){
        AppWidgetManager m=AppWidgetManager.getInstance(this);
        if(m.isRequestPinAppWidgetSupported() && m.requestPinAppWidget(new ComponentName(this,SakuWidget.class),null,null)) return;
        new AlertDialog.Builder(this).setTitle("Pasang widget Saku")
            .setMessage("Tekan lama area kosong di layar utama HP, pilih Widget, lalu seret Saku ke layar utama.")
            .setPositiveButton("Mengerti",null).show();
    }

    private final class PaperArt extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        PaperArt(){super(MainActivity.this);}
        void rect(Canvas c,float x,float y,float w,float h,float r,int color){
            p.setColor(color);c.drawRoundRect(x,y,x+w,y+h,r,r,p);
        }
        @Override protected void onDraw(Canvas c){
            c.scale(getWidth()/163f,getHeight()/126f);
            p.setColor(0xffebe8ef);c.drawOval(21,108,145,119,p);
            c.save(); c.rotate(-14,76,62);
            rect(c,37,15,78,91,13,0xffffcf65); c.restore();
            c.save(); c.rotate(9,87,60);
            rect(c,52,14,77,94,13,INK); rect(c,50,11,77,94,13,0xffd6cdff);
            rect(c,61,23,55,70,7,WHITE);
            for(int i=0;i<3;i++) rect(c,70,38+i*12,i==2?23:36,4,2,i==0?VIOLET:0xffb6addf);
            c.restore();
            c.save(); c.rotate(35,126,81);
            rect(c,118,48,15,68,7,INK);rect(c,118,49,15,56,5,VIOLET);
            rect(c,118,58,15,5,0,0xffffd872);c.restore();
            rect(c,13,22,18,4,2,VIOLET);rect(c,20,15,4,18,2,VIOLET);
            p.setColor(0xffffb441);c.drawCircle(148,34,5,p);
            p.setColor(0xff87cda9);c.drawCircle(14,85,4,p);
        }
    }
}
