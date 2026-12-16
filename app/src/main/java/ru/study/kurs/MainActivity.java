package ru.study.kurs;
import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import android.text.*;
import android.content.SharedPreferences;
import android.graphics.drawable.GradientDrawable;
import java.util.*;

public class MainActivity extends Activity {
    private Rates rates;
    private SharedPreferences prefs;
    private LinearLayout body;
    private Spinner from,to;
    private EditText amount;
    private TextView result,status;
    private Button refresh;
    private int dp(int x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private <T extends View> T add(T v){
        body.addView(v,-1,-2);
        return v;
    }
    private TextView label(String s,int size){
        TextView t=add(new TextView(this));
        t.setText(s); t.setTextSize(size); t.setTextColor(0xff183849);
        t.setPadding(0,dp(9),0,dp(9));
        return t;
    }
    private Button button(String s){
        Button b=add(new Button(this));
        b.setAllCaps(false); b.setText(s); b.setTextColor(0xff006857);
        return b;
    }
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        prefs=getSharedPreferences("kurs",MODE_PRIVATE);
        ScrollView scroll=new ScrollView(this);
        body=new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(24),dp(24),dp(24),dp(32));
        scroll.setBackgroundColor(0xfff3f7f6);
        scroll.addView(body);
        scroll.setOnApplyWindowInsetsListener((v,i)->{
            v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
                         i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());
            return i;
        });
        setContentView(scroll);
        label("КУРС    /    БАНК РОССИИ",13).setTextColor(0xff006857);
        label("Конвертер валют",28);
        status=label("Загрузка курсов…",15);
        label("Сумма",14);
        amount=add(new EditText(this));
        amount.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,-"));
        amount.setRawInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amount.setTextSize(24); amount.setText("100");
        label("Из валюты",14);
        from=add(new Spinner(this)); from.setMinimumHeight(dp(48));
        Button swap=button("⇅   Поменять местами");
        label("В валюту",14);
        to=add(new Spinner(this)); to.setMinimumHeight(dp(48));
        result=label("—",26);
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(0xff123e44); bg.setCornerRadius(dp(18));
        result.setBackground(bg); result.setTextColor(0xffffffff);
        result.setPadding(dp(18),dp(22),dp(18),dp(22));
        refresh=button("Обновить курсы");
        button("Все курсы к рублю").setOnClickListener(v->showRates());
        button("Как считается сумма").setOnClickListener(v->dialog("О расчёте",
            "Сумма умножается на цену исходной валюты в рублях и делится на цену целевой. Номинал учтён. Итог округляется до сотых. Комиссии банка не учитываются."));
        swap.setOnClickListener(v->{
            if(rates==null)return;
            int a=from.getSelectedItemPosition();
            from.setSelection(to.getSelectedItemPosition());to.setSelection(a);calculate();
        });
        AdapterView.OnItemSelectedListener listen=new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){ calculate(); }
            public void onNothingSelected(AdapterView<?> p){}
        };
        from.setOnItemSelectedListener(listen);to.setOnItemSelectedListener(listen);
        amount.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){calculate();}
            public void afterTextChanged(Editable s){}
        });
        refresh.setOnClickListener(v->update());
        String xml=prefs.getString("xml","");
        if(!xml.isEmpty())try{bind(Feed.parse(xml));}catch(Exception ignored){status.setText("Кэш недоступен");}
        update();
    }
    private void dialog(String title,String message){
        new android.app.AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton("Закрыть",null).show();
    }
    private void showRates(){
        if(rates==null){dialog("Нет данных","Подключитесь к сети и обновите курсы.");return;}
        StringBuilder list=new StringBuilder();
        for(String code:rates.rub.keySet())
            list.append(code).append("    ").append(rates.rub.get(code).stripTrailingZeros().toPlainString()).append(" ₽\n");
        dialog("За 1 единицу • "+rates.date,list.toString());
    }
    private void bind(Rates next){
        Object a=from.getSelectedItem(), b=to.getSelectedItem();
        rates=next;
        List<String> codes=new ArrayList<>(rates.rub.keySet());
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,codes);
        from.setAdapter(adapter);to.setAdapter(adapter);
        from.setSelection(codes.indexOf(codes.contains(a)?a:"USD"));
        to.setSelection(codes.indexOf(codes.contains(b)?b:"RUB"));
        calculate();
    }
    private void calculate(){
        if(rates==null||from.getSelectedItem()==null||to.getSelectedItem()==null)return;
        String a=from.getSelectedItem().toString(),b=to.getSelectedItem().toString();
        try{result.setText(rates.convert(amount.getText().toString(),a,b)+" "+b);}
        catch(IllegalArgumentException ex){result.setText("Введите сумму от 0. До 12 цифр до запятой и до 4 после неё.");}
    }
    private void update(){
        refresh.setEnabled(false);
        status.setText(rates==null?"Загрузка…":"Сохранено на "+rates.date+" • обновляем…");
        new Thread(()->{
            try{
                String xml=Feed.download();
                Rates next=Feed.parse(xml);
                runOnUiThread(()->{
                    if(isDestroyed())return;
                    prefs.edit().putString("xml",xml).apply();
                    bind(next);status.setText("Курсы на "+next.date);refresh.setEnabled(true);
                });
            }catch(Exception e){
                runOnUiThread(()->{
                    if(isDestroyed())return;
                    status.setText(rates==null?"Нет курсов. Проверьте сеть и повторите загрузку.":
                        "Обновление не удалось. Сохранённые курсы на "+rates.date);
                    refresh.setEnabled(true);
                });
            }
        }).start();
    }
}
