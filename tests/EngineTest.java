package com.powerchess.game;
import java.util.*;
public class EngineTest {
    static int s(String a){return (8-(a.charAt(1)-'0'))*8+a.charAt(0)-'a';}
    static int n=0; static void ok(boolean x,String msg){n++;if(!x)throw new AssertionError(msg);}
    static Engine empty(){Engine e=new Engine();Arrays.fill(e.board,0);Arrays.fill(e.pawnMoved,false);e.board[s("a1")]=Engine.K;e.board[s("h8")]=-Engine.K;e.rights=0;return e;}
    static Engine collision(String friend){Engine e=empty();e.board[s("b4")]=Engine.R;e.board[s(friend)]=Engine.P;return e;}
    static Engine.Move shot(Engine e,int p){return e.shot(s("b4"),1,0,p);}
    static Engine.Move move(Engine e,String f,String t){for(Engine.Move m:e.normal(s(f)))if(m.to==s(t))return m;throw new AssertionError("No move "+f+t);}
    public static void main(String[] args){
        Engine e=new Engine();ok(e.board[s("d1")]==Engine.Q&&e.board[s("d8")]==-Engine.Q,"queen positions");ok(e.normal(s("e2")).size()==2,"pawn two options");ok(e.normal(s("g1")).size()==2,"knight moves");ok(e.commit(move(e,"e2","e4"),Engine.Q)&&e.ep==s("e3")&&e.turn==-1,"double pawn step");
        e=collision("e4");Engine.Move m=shot(e,2);ok(m.to==s("d4")&&m.after[s("e4")]==Engine.P,"low before impact");m=shot(e,3);ok(m.to==s("d4")&&m.after[s("e4")]==Engine.P,"exact contact no push");for(int p:new int[]{4,5,6,7,8,32}){m=shot(e,p);ok(m.to==s("e4")&&m.after[s("f4")]==Engine.P,"push with residual "+p);}
        e=collision("h4");m=shot(e,7);ok(m.to==s("f4")&&m.after[s("h4")]==Engine.P,"wall rebound");m=shot(e,6);ok(m.to==s("g4"),"wall low power stops");
        e=collision("e4");e.push=false;m=shot(e,20);ok(m.to==s("d4")&&m.pushedFrom==-1,"stop setting");e.push=true;e.board[s("f4")]=-Engine.N;m=shot(e,20);ok(m.to==s("d4")&&m.after[s("f4")]==-Engine.N,"blocked push");
        e=empty();e.board[s("b4")]=Engine.R;e.board[s("e4")]=-Engine.N;m=shot(e,20);ok(m.to==s("e4")&&m.captured==-Engine.N,"single capture");
        e=empty();e.board[s("b4")]=Engine.R;m=shot(e,8);ok(m.to==s("f4"),"empty wall reflection");
        e=empty();e.board[s("b4")]=Engine.B;m=e.shot(s("b4"),1,-1,24);for(Engine.Step step:m.steps)ok((step.to%8+step.to/8)%2==(s("b4")%8+s("b4")/8)%2,"bishop color");
        e=empty();e.board[s("a1")]=0;e.board[s("e1")]=Engine.K;e.board[s("e2")]=Engine.R;e.board[s("e8")]=-Engine.R;m=e.shot(s("e2"),1,0,2);ok(!e.safe(m)&&!e.commit(m,Engine.Q)&&e.turn==1,"pin unsafe rejected");
        e=empty();e.board[s("a1")]=0;e.board[s("e1")]=Engine.K;e.board[s("e8")]=-Engine.R;e.board[s("b4")]=Engine.R;ok(e.inCheck(),"check");m=shot(e,2);ok(!e.commit(m,Engine.Q)&&e.result.contains("failed check"),"failed defense");
        e=empty();e.board[s("a1")]=0;e.board[s("e1")]=Engine.K;e.board[s("e8")]=-Engine.R;e.board[s("b4")]=Engine.R;m=shot(e,3);ok(e.commit(m,Engine.Q)&&!Engine.checked(e.board,1),"successful defense");
        e=empty();e.board[s("a1")]=0;e.board[s("e1")]=Engine.K;e.board[s("h1")]=Engine.R;e.rights=1;ok(e.commit(move(e,"e1","g1"),Engine.Q)&&e.board[s("f1")]==Engine.R,"castle");
        e=empty();e.board[s("e5")]=Engine.P;e.board[s("d7")]=-Engine.P;e.turn=-1;e.commit(move(e,"d7","d5"),Engine.Q);ok(e.commit(move(e,"e5","d6"),Engine.Q)&&e.board[s("d5")]==0,"en passant");
        e=empty();e.board[s("b7")]=Engine.P;ok(e.commit(move(e,"b7","b8"),Engine.N)&&e.board[s("b8")]==Engine.N,"promotion");
        e=empty();e.board[s("b5")]=Engine.R;e.board[s("b7")]=Engine.P;m=e.shot(s("b5"),0,-1,4);ok(m.promoteAt==s("b8")&&e.commit(m,Engine.Q)&&e.board[s("b8")]==Engine.Q,"push promotion");
        e=new Engine();Random rng=new Random(42);for(int t=0;t<120&&e.result.isEmpty();t++){ArrayList<Engine.Move> moves=new ArrayList<>();for(int f=0;f<64;f++)if(Engine.sign(e.board[f])==e.turn){if(!Engine.slider(e.board[f]))moves.addAll(e.normal(f));else for(int[] d:Engine.DIR)for(int p=1;p<=e.maxPower;p++){m=e.shot(f,d[0],d[1],p);if(e.safe(m))moves.add(m);}}if(moves.isEmpty())break;int turn=e.turn;ok(e.commit(moves.get(rng.nextInt(moves.size())),Engine.Q),"random legal commit");ok(!Engine.checked(e.board,turn),"random king safety");ok(Arrays.stream(e.board).filter(v->v==Engine.K).count()==1&&Arrays.stream(e.board).filter(v->v==-Engine.K).count()==1,"kings retained");}
        System.out.println("PASS: "+n+" assertions");
    }
}
