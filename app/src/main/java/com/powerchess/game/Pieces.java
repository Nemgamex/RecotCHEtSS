package com.powerchess.game;
import android.graphics.*;
/** Original vector silhouettes; no device-dependent chess fonts for the board. */
final class Pieces {
    static String glyph(int p){return new String[]{"","♟","♞","♝","♜","♛","♚"}[p];}
    static Path polygon(float... xy){Path p=new Path();p.moveTo(xy[0],xy[1]);for(int i=2;i<xy.length;i+=2)p.lineTo(xy[i],xy[i+1]);p.close();return p;}
    static void shape(Canvas c,Paint p,Path path,int fill,int line){p.setStyle(Paint.Style.FILL);p.setColor(fill);c.drawPath(path,p);p.setColor(line);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.3f);p.setStrokeJoin(Paint.Join.ROUND);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
    static void ellipse(Canvas c,Paint p,float l,float t,float r,float b,int fill,int line){Path q=new Path();q.addOval(l,t,r,b,Path.Direction.CW);shape(c,p,q,fill,line);}
    static void draw(Canvas c,Paint p,int piece,float x,float y,float size){if(piece==0)return;c.save();c.translate(x-size/2,y-size/2);c.scale(size/100,size/100);int fill=piece>0?0xfffff7df:0xff1a232d,line=piece>0?0xff2c3535:0xffd9e1dc,shade=piece>0?0xffd7c7a4:0xff394856;
        p.setStyle(Paint.Style.FILL);p.setColor(0x38000000);c.drawOval(16,83,84,96,p);
        int k=Math.abs(piece);Path q;
        switch(k){
            case Engine.P:
                q=new Path();q.moveTo(35,76);q.cubicTo(41,65,43,57,39,46);q.lineTo(61,46);q.cubicTo(57,57,59,65,65,76);q.close();shape(c,p,q,fill,line);ellipse(c,p,34,19,66,51,fill,line);break;
            case Engine.R:
                shape(c,p,polygon(28,18,38,18,38,29,45,29,45,18,55,18,55,29,62,29,62,18,72,18,72,38,64,45,61,70,70,78,30,78,39,70,36,45,28,38),fill,line);p.setColor(line);p.setStrokeWidth(2);c.drawLine(37,45,63,45,p);break;
            case Engine.N:
                q=new Path();q.moveTo(28,77);q.cubicTo(28,57,38,52,48,44);q.lineTo(35,50);q.lineTo(23,42);q.lineTo(40,24);q.lineTo(44,12);q.lineTo(54,23);q.cubicTo(77,25,78,48,69,77);q.close();shape(c,p,q,fill,line);p.setColor(line);c.drawCircle(44,34,3,p);p.setStrokeWidth(2.5f);c.drawLine(59,30,64,54,p);break;
            case Engine.B:
                q=new Path();q.moveTo(29,78);q.cubicTo(40,67,43,59,38,51);q.cubicTo(21,39,35,23,50,14);q.cubicTo(65,23,79,39,62,51);q.cubicTo(57,59,60,67,71,78);q.close();shape(c,p,q,fill,line);ellipse(c,p,45,7,55,17,fill,line);p.setColor(line);p.setStrokeWidth(3);c.drawLine(55,26,46,41,p);break;
            case Engine.Q:
                shape(c,p,polygon(30,78,39,64,33,48,22,26,40,41,50,19,60,41,78,26,67,48,61,64,70,78),fill,line);ellipse(c,p,16,19,28,31,fill,line);ellipse(c,p,44,12,56,24,fill,line);ellipse(c,p,72,19,84,31,fill,line);p.setColor(line);p.setStrokeWidth(2);c.drawLine(34,49,66,49,p);break;
            case Engine.K:
                q=new Path();q.moveTo(30,78);q.lineTo(39,65);q.lineTo(34,49);q.cubicTo(12,40,25,22,42,29);q.lineTo(50,37);q.lineTo(58,29);q.cubicTo(75,22,88,40,66,49);q.lineTo(61,65);q.lineTo(70,78);q.close();shape(c,p,q,fill,line);shape(c,p,polygon(45,8,55,8,55,17,64,17,64,27,55,27,55,38,45,38,45,27,36,27,36,17,45,17),fill,line);p.setColor(line);p.setStrokeWidth(2);c.drawLine(36,50,64,50,p);break;
        }
        shape(c,p,polygon(30,72,70,72,75,79,75,84,25,84,25,79),shade,line);
        shape(c,p,polygon(24,82,76,82,83,88,83,92,17,92,17,88),fill,line);c.restore();
    }
}
