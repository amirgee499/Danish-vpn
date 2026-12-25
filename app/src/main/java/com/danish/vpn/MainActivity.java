package com.danish.vpn;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.VpnService;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.*;
import com.wireguard.android.backend.GoBackend;
import com.wireguard.android.backend.Tunnel;
import com.wireguard.config.Config;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
 private static final int PICK=10, AUTHORIZE=11;
 private static final ExecutorService WORK=Executors.newSingleThreadExecutor();
 private static GoBackend backend;
 private static volatile Config config;
 private static volatile boolean busy;
 private static final Tunnel TUNNEL=new Tunnel(){
 public String getName(){return "DanishVPN";}
 public void onStateChange(State state){}
 };
 private final int bg=Color.rgb(12,23,22),green=Color.rgb(82,230,165),muted=Color.rgb(164,187,180);
 private TextView status,profile;
 private Button connect,choose;
 private final android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable ticker=new Runnable(){public void run(){refresh();handler.postDelayed(this,1000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);if(backend==null)backend=new GoBackend(getApplicationContext());
 getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(bg);
 LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setGravity(Gravity.CENTER_HORIZONTAL);root.setPadding(dp(24),dp(55),dp(24),dp(30));scroll.addView(root);setContentView(scroll);
 ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.shield);root.addView(logo,new LinearLayout.LayoutParams(dp(86),dp(86)));
 root.addView(label("DANISH VPN",32,Color.WHITE,true));root.addView(label("PRIVATE CONNECTION  •  WIREGUARD",12,muted,false));
 root.addView(new Space(this),new LinearLayout.LayoutParams(1,dp(40)));
 status=label("Disconnected",24,muted,true);root.addView(status);
 profile=label("Import your server profile to start",14,muted,false);root.addView(profile);
 connect=button("CONNECT",green,bg);root.addView(connect,params(76,28));connect.setOnClickListener(v->toggle());
 choose=button("IMPORT SERVER PROFILE",Color.rgb(28,49,45),Color.WHITE);root.addView(choose,params(56,16));choose.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,PICK);});
 root.addView(label("A valid WireGuard server profile is required. Tunnel state does not verify internet reachability.",13,muted,false));refresh();
 }
 private int dp(int n){return (int)(getResources().getDisplayMetrics().density*n+0.5f);}
 private LinearLayout.LayoutParams params(int h,int top){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(h));p.topMargin=dp(top);return p;}
 private TextView label(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);t.setPadding(0,dp(8),0,dp(8));if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
 private Button button(String s,int color,int text){Button b=new Button(this);b.setText(s);b.setTextColor(text);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(20));b.setBackground(d);return b;}
 private boolean isUp(){try{return backend.getState(TUNNEL)==Tunnel.State.UP;}catch(Exception e){return false;}}
 private void refresh(){boolean up=isUp();status.setText(busy?"Working…":up?"Tunnel active":"Disconnected");status.setTextColor(up?green:muted);profile.setText(config==null?"Import your server profile to start":"WireGuard profile loaded (in memory)");connect.setText(up?"DISCONNECT":"CONNECT");connect.setEnabled(!busy&&(up||config!=null));choose.setEnabled(!busy&&!up);}
 private void toggle(){if(busy)return;if(isUp()){change(false);return;}if(config==null)return;Intent consent=VpnService.prepare(this);if(consent!=null)startActivityForResult(consent,AUTHORIZE);else change(true);}
 private void change(boolean up){if(busy)return;busy=true;refresh();final Config selected=config;WORK.execute(()->{String error=null;try{backend.setState(TUNNEL,up?Tunnel.State.UP:Tunnel.State.DOWN,up?selected:null);}catch(Exception e){error="VPN operation failed. Check permissions and profile.";}final String msg=error;busy=false;runOnUiThread(()->{if(!isFinishing()){refresh();if(msg!=null)Toast.makeText(this,msg,Toast.LENGTH_LONG).show();}});});}
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(result!=RESULT_OK)return;if(req==AUTHORIZE){change(true);return;}if(req==PICK&&data!=null&&data.getData()!=null&&!isUp()&&!busy){busy=true;refresh();WORK.execute(()->{boolean ok=false;try(InputStream in=getContentResolver().openInputStream(data.getData())){if(in!=null){config=Config.parse(in);ok=true;}}catch(Exception ignored){}final boolean success=ok;busy=false;runOnUiThread(()->{if(!isFinishing()){refresh();Toast.makeText(this,success?"Profile loaded":"Invalid WireGuard profile",Toast.LENGTH_LONG).show();}});});}}
 @Override protected void onResume(){super.onResume();handler.removeCallbacks(ticker);handler.post(ticker);}
 @Override protected void onPause(){handler.removeCallbacks(ticker);super.onPause();}
}
