package id.ankaprima.saku;

import android.app.Activity;
import android.graphics.*;
import android.graphics.drawable.*;
import android.content.res.ColorStateList;
import android.os.*;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.function.Consumer;

abstract class Screen extends Activity {
    static final int INK=0xff28223e, MUTED=0xff686277, BG=0xfffaf9f6, VIOLET=0xff5c45c6,
        PALE=0xffeae5ff, WHITE=Color.WHITE, RED=0xffab3645, FILL=-1, WRAP=-2;
    static final int[] PAPERS={WHITE,0xffffedb6,0xffe8e2ff,0xffd7f1e3,0xffffdeda,0xffdbeeff};
    static final String[] COLORS={"Putih","Madu","Ungu","Mint","Persik","Biru"};
    Store db;
    LinearLayout root;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        db=new Store(this);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        root=column();
        root.setBackgroundColor(BG);
        root.setFocusableInTouchMode(true);
        root.setOnApplyWindowInsetsListener((v,i)->{
            if (Build.VERSION.SDK_INT>=30) {
                Insets inset=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
                v.setPadding(inset.left,inset.top,inset.right,inset.bottom);
            } else v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(root);
    }

    @Override protected void onDestroy() { db.close(); super.onDestroy(); }
    int dp(int n) { return Math.round(n*getResources().getDisplayMetrics().density); }
    LinearLayout column() {
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }
    LinearLayout row() {
        LinearLayout l=new LinearLayout(this);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
    void pad(View v,int x,int y) { v.setPadding(dp(x),dp(y),dp(x),dp(y)); }
    void gap(LinearLayout l,int n) { l.addView(new Space(this),dp(n),dp(n)); }
    void flex(LinearLayout l,View v) {
        boolean h=l.getOrientation()==LinearLayout.HORIZONTAL;
        l.addView(v,new LinearLayout.LayoutParams(h?0:FILL,h?WRAP:0,1));
    }
    GradientDrawable paper(int color,int radius) {
        GradientDrawable d=new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }
    void action(View v,int color,int r,View.OnClickListener listener) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x236357a0),paper(color,r),paper(WHITE,r)));
        v.setOnClickListener(listener);
    }
    TextView text(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(size);
        if(bold) t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        t.setIncludeFontPadding(false);
        return t;
    }
    ImageView icon(int resource,int color) {
        ImageView v=new ImageView(this);
        v.setImageResource(resource);
        if(color!=0) v.setColorFilter(color);
        return v;
    }
    ImageView button(LinearLayout parent,int resource,String label,View.OnClickListener listener) {
        ImageView b=icon(resource,INK);
        b.setContentDescription(label);
        b.setTooltipText(label);
        action(b,0,24,listener);
        pad(b,12,12);
        parent.addView(b,dp(48),dp(48));
        return b;
    }
    LinearLayout pill(String label,int image,int color,int fg,View.OnClickListener listener) {
        LinearLayout b=row();
        b.setGravity(Gravity.CENTER);
        action(b,color,18,listener);
        b.setMinimumHeight(dp(54));
        pad(b,8,10);
        b.addView(icon(image,fg),dp(22),dp(22));
        gap(b,7);
        b.addView(text(label,16,fg,true));
        b.setContentDescription(label);
        return b;
    }
    EditText field(String hint,int size,boolean single) {
        EditText e=new EditText(this);
        e.setBackground(null);
        e.setTextSize(size);
        e.setHint(hint);
        e.setHintTextColor(0xff797489);
        e.setTextColor(INK);
        e.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        e.setSingleLine(single);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES |
                (single ? 0 : InputType.TYPE_TEXT_FLAG_MULTI_LINE));
        pad(e,0,6);
        return e;
    }
    void watch(EditText e,Consumer<String> fn) {
        e.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) {}
            public void afterTextChanged(Editable s) { fn.accept(s.toString()); }
        });
    }
    void keyboard(EditText e) {
        e.requestFocus();
        e.postDelayed(()->{
            if(e.hasFocus()) getSystemService(InputMethodManager.class).showSoftInput(e,InputMethodManager.SHOW_IMPLICIT);
        },160);
    }
    void tell(String msg) { Toast.makeText(this,msg,Toast.LENGTH_SHORT).show(); }
}
