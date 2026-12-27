package id.ankaprima.saku;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.graphics.Paint;
import android.os.*;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.*;
import java.util.ArrayList;

public final class EditorActivity extends Screen {
    private final Handler timer=new Handler(Looper.getMainLooper());
    private final Runnable autosave=()->save(false);
    private final ArrayList<ImageView> choices=new ArrayList<>();
    private Note note;
    private EditText title, body;
    private TextView status;
    private ImageView pin;
    private LinearLayout rows;
    private boolean dirty,discarded;

    @Override protected void onCreate(Bundle state){
        super.onCreate(state);
        long id=state==null?getIntent().getLongExtra("id",0):state.getLong("id");
        note=id==0?new Note():db.get(id);
        if(note==null || note.trashed){finish();return;}
        if(id==0) note.list=getIntent().getBooleanExtra("list",false);
        if(state!=null && id==0) {
            note.color=state.getInt("color");
            note.pinned=state.getBoolean("pinned");
        }
        LinearLayout top=row();
        pad(top,5,6);
        button(top,R.drawable.ic_back,"Kembali",v->leave());
        status=text(id==0?"Baru":"Tersimpan",13,MUTED,false);
        flex(top,status);
        pin=button(top,R.drawable.ic_pin,"Sematkan",v->{note.pinned=!note.pinned;style();changed();});
        button(top,R.drawable.ic_share,"Bagikan",v->share());
        button(top,R.drawable.ic_trash,"Hapus",v->remove());
        root.addView(top,FILL,WRAP);

        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout content=column();
        pad(content,21,4);
        title=field("Judul",27,true);
        title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));
        title.setText(note.title);
        title.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        watch(title,s->{note.title=s;changed();});
        content.addView(title,FILL,WRAP);
        gap(content,8);
        if(note.list) {
            rows=column();
            content.addView(rows,FILL,WRAP);
            for(Note.Item item:note.items) insert(item,rows.getChildCount());
            if(note.items.isEmpty()) addItem(0,false);
            LinearLayout more=pill("Tambah item",R.drawable.ic_add,0,VIOLET,v->addItem(note.items.size(),true));
            more.setGravity(Gravity.CENTER_VERTICAL);
            content.addView(more,FILL,WRAP);
        } else {
            body=field("Tulis sesuatu…",18,false);
            body.setGravity(Gravity.TOP|Gravity.START);
            body.setLineSpacing(0,1.24f);
            body.setText(note.body);
            body.setMinimumHeight(dp(160));
            watch(body,s->{note.body=s;changed();});
            content.addView(body,FILL,WRAP);
            content.setOnClickListener(v->keyboard(body));
        }
        title.setOnEditorActionListener((v,action,event)->{
            if(action!=EditorInfo.IME_ACTION_NEXT) return false;
            keyboard(note.list?itemField(0):body);return true;
        });
        scroll.addView(content,FILL,WRAP);
        flex(root,scroll);

        LinearLayout bottom=row(),colors=row();
        pad(bottom,8,8);
        HorizontalScrollView palette=new HorizontalScrollView(this);
        palette.setHorizontalScrollBarEnabled(false);
        palette.addView(colors);
        flex(bottom,palette);
        for(int i=0;i<PAPERS.length;i++){
            final int index=i;
            ImageView swatch=button(colors,R.drawable.ic_done,COLORS[i],v->{note.color=index;style();changed();});
            choices.add(swatch);
        }
        gap(bottom,5);
        ImageView done=button(bottom,R.drawable.ic_done,"Simpan dan tutup",v->leave());
        done.setBackground(paper(INK,25));done.setColorFilter(WHITE);
        root.addView(bottom,FILL,WRAP);
        style();
        if(id==0) {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE |
                WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            keyboard(note.list?itemField(0):body);
        } else if(state!=null && state.getInt("focus",-1)>=0){
            int field=state.getInt("focus");
            EditText e=field==0?title:note.list?itemField(Math.min(field-1,rows.getChildCount()-1)):body;
            e.setSelection(Math.min(e.length(),state.getInt("position",0)));
            keyboard(e);
        }
    }

    private void style(){
        root.setBackgroundColor(PAPERS[note.color]);
        pin.setBackground(paper(note.pinned?0x22a287ff:0,24));
        pin.setColorFilter(note.pinned?VIOLET:INK);
        pin.setRotation(note.pinned?0:32);
        pin.setContentDescription(note.pinned?"Lepas sematan":"Sematkan");
        pin.setTooltipText(pin.getContentDescription());
        for(int i=0;i<choices.size();i++){
            ImageView b=choices.get(i);
            boolean active=note.color==i;
            android.graphics.drawable.GradientDrawable d=paper(PAPERS[i],20);
            d.setStroke(dp(active?2:1),active?INK:0x33766b85);
            b.setBackground(new android.graphics.drawable.InsetDrawable(d,dp(6)));
            b.setImageAlpha(active?255:0);
            b.setSelected(active);
        }
    }
    private EditText itemField(int index){
        return (EditText)((LinearLayout)rows.getChildAt(index)).getChildAt(1);
    }
    private void addItem(int index,boolean focus){
        Note.Item item=new Note.Item("",false);
        note.items.add(index,item);
        EditText field=insert(item,index);
        if(focus) keyboard(field);
    }
    private EditText insert(Note.Item item,int index){
        LinearLayout line=row();
        EditText e=field("Item daftar",17,true);
        e.setText(item.text);
        e.setImeOptions(EditorInfo.IME_ACTION_NEXT|EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        ImageView box=button(line,R.drawable.ic_box,"Centang",v->{
            item.done=!item.done;
            mark((ImageView)v,e,item);
            changed();
        });
        mark(box,e,item);
        flex(line,e);
        watch(e,s->{item.text=s;changed();});
        e.setOnEditorActionListener((v,action,event)->{
            if(event!=null && event.getKeyCode()!=KeyEvent.KEYCODE_ENTER) return false;
            if(event==null || event.getAction()==KeyEvent.ACTION_DOWN) addItem(rows.indexOfChild(line)+1,true);
            return true;
        });
        button(line,R.drawable.ic_close,"Hapus item",v->{
            int pos=rows.indexOfChild(line);
            rows.removeView(line);
            note.items.remove(item);
            if(note.items.isEmpty()) addItem(0,true);
            else keyboard(itemField(Math.min(pos,note.items.size()-1)));
            changed();
        });
        rows.addView(line,index,new LinearLayout.LayoutParams(FILL,WRAP));
        return e;
    }
    private void mark(ImageView box,EditText e,Note.Item item){
        box.setImageResource(item.done?R.drawable.ic_checked:R.drawable.ic_box);
        box.setColorFilter(item.done?VIOLET:MUTED);
        box.setContentDescription(item.done?"Batal centang":"Centang");
        box.setTooltipText(box.getContentDescription());
        e.setPaintFlags(item.done?e.getPaintFlags()|Paint.STRIKE_THRU_TEXT_FLAG:e.getPaintFlags()&~Paint.STRIKE_THRU_TEXT_FLAG);
        e.setTextColor(item.done?MUTED:INK);
    }

    private void changed(){
        dirty=true;
        timer.removeCallbacks(autosave);
        status.setText("Menulis…");
        timer.postDelayed(autosave,350);
    }
    private boolean save(boolean closing){
        timer.removeCallbacks(autosave);
        if(note==null || discarded || !dirty) return true;
        if(note.empty()){
            status.setText(note.id==0?"Baru":"Kosong");
            if(!closing || note.id==0) return true;
            // Keep the last nonempty version recoverable if the editor was cleared.
            Note previous=db.get(note.id);
            if(previous==null) return true;
            previous.trashed=true;
            db.save(previous);
            discarded=true;
            tell("Dipindahkan ke Sampah");
            return true;
        }
        try {
            db.save(note);
            dirty=false;
            status.setText("Tersimpan");
            return true;
        } catch(SQLiteException error){
            status.setText("Gagal");
            tell("Gagal menyimpan. Periksa ruang di HP.");
            return false;
        }
    }
    private void leave(){ if(save(true)) finish(); }
    @Override public void onBackPressed(){leave();}
    @Override protected void onPause(){
        save(isFinishing());
        super.onPause();
    }
    @Override protected void onDestroy(){timer.removeCallbacks(autosave);super.onDestroy();}
    @Override protected void onSaveInstanceState(Bundle state){
        save(false);
        if(note!=null) {
            state.putLong("id",note.id);
            state.putInt("color",note.color);
            state.putBoolean("pinned",note.pinned);
            View v=getCurrentFocus();
            if(v instanceof EditText) {
                state.putInt("focus",v==title?0:v==body?1:rows.indexOfChild((View)v.getParent())+1);
                state.putInt("position",Math.max(0,((EditText)v).getSelectionStart()));
            }
        }
        super.onSaveInstanceState(state);
    }
    private void share(){
        if(note.empty()){tell("Tulis sesuatu dulu.");return;}
        Intent send=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,note.shareText());
        startActivity(Intent.createChooser(send,"Bagikan catatan"));
    }
    private void remove(){
        if(note.id==0&&note.empty()){finish();return;}
        new AlertDialog.Builder(this).setTitle("Pindahkan ke Sampah?")
            .setMessage("Kamu bisa memulihkannya dari Sampah.")
            .setNegativeButton("Batal",null)
            .setPositiveButton("Pindahkan",(d,i)->{
                note.trashed=true;
                dirty=true;
                if(save(true)){discarded=true;finish();}
                else note.trashed=false;
            }).show();
    }
}
