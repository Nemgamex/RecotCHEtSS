package com.powerchess.game;

import java.util.*;

/** Android-independent rules engine. Rows run from rank 8 to rank 1. */
public final class Engine {
    static final int P=1,N=2,B=3,R=4,Q=5,K=6;
    static final int[][] DIR={{-1,-1},{0,-1},{1,-1},{-1,0},{1,0},{-1,1},{0,1},{1,1}};
    static final String[] NAMES={"Pawn","Knight","Bishop","Rook","Queen","King"};
    public final int[] board=new int[64];
    public final boolean[] pawnMoved=new boolean[64];
    public int turn=1, rights=15, ep=-1, half=0, full=1;
    public int maxPower=32;
    public boolean push=true;
    public String result="";
    private final Map<String,Integer> repeats=new HashMap<>();
    public Engine(){ reset(); }
    public void reset(){
        Arrays.fill(board,0); Arrays.fill(pawnMoved,false);
        int[] back={R,N,B,Q,K,B,N,R};
        for(int i=0;i<8;i++){board[i]=-back[i]; board[8+i]=-P; board[48+i]=P; board[56+i]=back[i];}
        turn=1; rights=15; ep=-1;half=0;full=1;result="";repeats.clear();record();
    }
    static boolean on(int x,int y){return x>=0&&x<8&&y>=0&&y<8;}
    static int ix(int x,int y){return y*8+x;}
    static int sign(int p){return Integer.signum(p);}
    static String square(int i){return ""+(char)('a'+i%8)+(8-i/8);}
    static boolean slider(int p){p=Math.abs(p);return p==B||p==R||p==Q;}
    static boolean direction(int p,int dx,int dy){return (dx!=0||dy!=0)&&Math.abs(dx)<=1&&Math.abs(dy)<=1&&(Math.abs(p)==Q||(Math.abs(p)==B&&dx!=0&&dy!=0)||(Math.abs(p)==R&&(dx==0||dy==0)));}
    static boolean attacked(int[] b,int target,int by){
        if(target<0)return true;
        int tx=target%8,ty=target/8;
        for(int i=0;i<64;i++)if(sign(b[i])==by){
            int x=i%8,y=i/8,dx=tx-x,dy=ty-y,p=Math.abs(b[i]);
            if(p==P){if(Math.abs(dx)==1&&dy==-by)return true;}
            else if(p==N){if(Math.abs(dx)*Math.abs(dy)==2)return true;}
            else if(p==K){if(Math.max(Math.abs(dx),Math.abs(dy))==1)return true;}
            else if((dx!=0||dy!=0)&&((p!=B&&(dx==0||dy==0))||(p!=R&&Math.abs(dx)==Math.abs(dy)))){
                int sx=sign(dx),sy=sign(dy);x+=sx;y+=sy;
                while(on(x,y)){int j=ix(x,y);if(j==target)return true;if(b[j]!=0)break;x+=sx;y+=sy;}
            }
        }return false;
    }
    static boolean checked(int[] b,int color){int king=-1;for(int i=0;i<64;i++)if(b[i]==color*K){king=i;break;}return attacked(b,king,-color);}
    public boolean inCheck(){return checked(board,turn);}
    public static final class Step {
        final int from,to,piece, pushFrom,pushTo,pushPiece;
        Step(int a,int b,int p){this(a,b,p,-1,-1,0);}
        Step(int a,int b,int p,int pf,int pt,int pp){from=a;to=b;piece=p;pushFrom=pf;pushTo=pt;pushPiece=pp;}
    }
    public static final class Move {
        final int from; int to; final int piece; int captured=0, capturedAt=-1, pushedFrom=-1,pushedTo=-1,rookFrom=-1,rookTo=-1;
        int promoteAt=-1, stepsRequested=0; boolean shot=false;
        String event="";
        final int[] after; final boolean[] moved; final ArrayList<Step> steps=new ArrayList<>();
        Move(Engine e,int f){from=f;to=f;piece=e.board[f];after=e.board.clone();moved=e.pawnMoved.clone();}
        boolean changed(){return from!=to||captured!=0||pushedFrom>=0;}
        void step(int to){int prev=this.to; steps.add(new Step(prev,to,piece));after[prev]=0;moved[prev]=false;after[to]=piece;moved[to]=Math.abs(piece)==P;this.to=to;}
    }
    public Move shot(int f,int dx,int dy,int power){
        if(f<0||f>=64||sign(board[f])!=turn||!direction(board[f],dx,dy)||power<1||power>maxPower)return null;
        Move m=new Move(this,f);m.shot=true;m.stepsRequested=power;
        for(int i=0;i<power;i++){
            int x=m.to%8,y=m.to/8;
            if(!on(x+dx,y))dx=-dx;if(!on(x,y+dy))dy=-dy;
            int nx=x+dx,ny=y+dy,t=ix(nx,ny),other=m.after[t];
            if(other==0){m.step(t);continue;}
            if(sign(other)!=turn&&Math.abs(other)!=K){m.captured=other;m.capturedAt=t;m.step(t);m.event="Capture";break;}
            // A king is never captured or displaced; a hit against one stops the shot.
            if(sign(other)!=turn||Math.abs(other)==K||!push||power-i<=1){m.event="Hit & stop";break;}
            int px=nx+dx,py=ny+dy;
            if(!on(px,py)){
                int bx=x-dx,by=y-dy;
                if(on(bx,by)&&m.after[ix(bx,by)]==0){m.step(ix(bx,by));m.event="Wall rebound";}else m.event="Hit & stop";
                break;
            }
            int dest=ix(px,py);
            if(m.after[dest]!=0){m.event="Blocked push";break;}
            m.steps.add(new Step(m.to,t,m.piece,t,dest,other));
            m.after[m.to]=0;m.moved[m.to]=false;m.after[dest]=other;m.moved[dest]=Math.abs(other)==P;
            m.after[t]=m.piece;m.moved[t]=false;m.to=t;m.pushedFrom=t;m.pushedTo=dest;
            if(Math.abs(other)==P&&py==(turn==1?0:7))m.promoteAt=dest;
            m.event="Hit & push";break;
        }
        if(m.event.isEmpty())m.event="Momentum exhausted";
        return m;
    }
    public boolean safe(Move m){return m!=null&&m.changed()&&!checked(m.after,turn);}
    public List<Move> normal(int f){
        ArrayList<Move> out=new ArrayList<>();if(f<0||f>=64||sign(board[f])!=turn||slider(board[f]))return out;
        int p=Math.abs(board[f]),x=f%8,y=f/8;
        if(p==P){int ny=y-turn;if(on(x,ny)&&board[ix(x,ny)]==0){add(out,f,ix(x,ny),false,-1,-1);if(y==(turn==1?6:1)&&!pawnMoved[f]&&board[ix(x,y-2*turn)]==0)add(out,f,ix(x,y-2*turn),false,-1,-1);}
            for(int dx:new int[]{-1,1})if(on(x+dx,ny)){int t=ix(x+dx,ny);if(sign(board[t])==-turn&&Math.abs(board[t])!=K)add(out,f,t,false,-1,-1);else if(t==ep&&board[t]==0&&board[ix(x+dx,y)]==-turn*P)add(out,f,t,true,-1,-1);}}
        else if(p==N){for(int dx=-2;dx<=2;dx++)for(int dy=-2;dy<=2;dy++)if(Math.abs(dx)*Math.abs(dy)==2&&on(x+dx,y+dy))add(out,f,ix(x+dx,y+dy),false,-1,-1);}
        else if(p==K){for(int[] d:DIR)if(on(x+d[0],y+d[1]))add(out,f,ix(x+d[0],y+d[1]),false,-1,-1);
            int home=turn==1?60:4,bit=turn==1?1:4;
            if(f==home&&!inCheck()){
                if((rights&bit)!=0&&board[f+3]==turn*R&&board[f+1]==0&&board[f+2]==0&&!attacked(board,f+1,-turn)&&!attacked(board,f+2,-turn))add(out,f,f+2,false,f+3,f+1);
                if((rights&(bit*2))!=0&&board[f-4]==turn*R&&board[f-1]==0&&board[f-2]==0&&board[f-3]==0&&!attacked(board,f-1,-turn)&&!attacked(board,f-2,-turn))add(out,f,f-2,false,f-4,f-1);
            }
        }return out;
    }
    private void add(List<Move> out,int f,int t,boolean en,int rf,int rt){
        if(sign(board[t])==turn||Math.abs(board[t])==K)return;
        Move m=new Move(this,f);m.capturedAt=en?t+8*turn:t;m.captured=board[m.capturedAt];if(m.captured!=0){m.after[m.capturedAt]=0;m.moved[m.capturedAt]=false;}
        m.step(t);if(rf>=0){m.rookFrom=rf;m.rookTo=rt;m.after[rf]=0;m.after[rt]=turn*R;m.event="Castling";}
        if(Math.abs(m.piece)==P&&(t/8==0||t/8==7))m.promoteAt=t;
        if(safe(m))out.add(m);
    }
    public boolean selectable(int f){
        if(f<0||f>=64||sign(board[f])!=turn)return false;
        if(!slider(board[f]))return !normal(f).isEmpty();
        for(int[] d:DIR)if(direction(board[f],d[0],d[1]))for(int p=1;p<=maxPower;p++)if(safe(shot(f,d[0],d[1],p)))return true;
        return false;
    }
    private int rookBit(int i){return i==63?1:i==56?2:i==7?4:i==0?8:0;}
    public boolean commit(Move m,int promote){
        if(!result.isEmpty()||m==null||sign(m.piece)!=turn)return false;
        if(!safe(m)){
            if(m.shot&&inCheck())result=(turn==1?"Black":"White")+" wins — failed check defence";
            return false;
        }
        if(Math.abs(m.piece)==K)rights&=turn==1?~3:~12;
        if(Math.abs(m.piece)==R)rights&=~rookBit(m.from);
        if(Math.abs(m.captured)==R)rights&=~rookBit(m.capturedAt);
        if(m.pushedFrom>=0&&Math.abs(board[m.pushedFrom])==R)rights&=~rookBit(m.pushedFrom);
        if(m.promoteAt>=0){if(promote<N||promote>Q)promote=Q;m.after[m.promoteAt]=turn*promote;m.moved[m.promoteAt]=false;}
        ep=!m.shot&&Math.abs(m.piece)==P&&Math.abs(m.to-m.from)==16?(m.to+m.from)/2:-1;
        half=Math.abs(m.piece)==P||m.captured!=0||(m.pushedTo>=0&&Math.abs(board[m.pushedFrom])==P)?0:half+1;
        System.arraycopy(m.after,0,board,0,64);System.arraycopy(m.moved,0,pawnMoved,0,64);
        if(turn==-1)full++;turn=-turn;record();evaluate();return true;
    }
    private String key(){boolean legalEp=false;if(ep>=0)for(int i=0;i<64&&!legalEp;i++)if(board[i]==turn*P)for(Move m:normal(i))if(m.to==ep&&m.capturedAt!=m.to){legalEp=true;break;}return Arrays.toString(board)+Arrays.toString(pawnMoved)+":"+turn+":"+rights+":"+(legalEp?ep:-1);}
    private void record(){String k=key();repeats.put(k,repeats.getOrDefault(k,0)+1);}
    public String claimable(){if(half>=100)return "50-move rule";if(repeats.getOrDefault(key(),0)>=3)return "Threefold repetition";return "";}
    private boolean insufficient(){int count=0,bishops=0,knights=0,color=-1;for(int i=0;i<64;i++){int p=Math.abs(board[i]);if(p==0||p==K)continue;count++;if(p==N)knights++;else if(p==B){bishops++;int c=(i%8+i/8)%2;if(color>=0&&color!=c)return false;color=c;}else return false;}return count==0||count==1&&(bishops+knights==1)||count==bishops;}
    private void evaluate(){boolean any=false;for(int i=0;i<64&&!any;i++)if(sign(board[i])==turn)any=selectable(i);
        if(!any){result=inCheck()?(turn==1?"Black":"White")+" wins — checkmate":"Draw — stalemate";return;}
        if(insufficient())result="Draw — insufficient material";else if(half>=150)result="Draw — 75-move rule";else if(repeats.getOrDefault(key(),0)>=5)result="Draw — fivefold repetition";
    }
}
