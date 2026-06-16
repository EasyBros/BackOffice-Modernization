<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<style type="text/css">
  body { margin:0; padding:0; font-family: Verdana,"Malgun Gothic",Arial,sans-serif; font-size:12px; color:#333;
    background:-webkit-linear-gradient(top,#dfe7ef 0%,#eef2f6 120px,#eef2f6 100%); background:linear-gradient(to bottom,#dfe7ef 0%,#eef2f6 120px,#eef2f6 100%); }
  a { color:#2f5b8a; }
  #wrap { width:960px; margin:0 auto; background:#fff; border-left:1px solid #c5d0db; border-right:1px solid #c5d0db; }
  #util { background:#455a6e; color:#cdd8e3; font-size:11px; padding:4px 14px; text-align:right; }
  #util a { color:#fff; text-decoration:none; }
  #util b { color:#ffd24d; }
  #header { padding:16px 20px 14px 20px; color:#fff;
    background:-webkit-linear-gradient(top,#5a8fc7 0%,#3b6ea5 50%,#2f5b8a 51%,#2f5b8a 100%); background:linear-gradient(to bottom,#5a8fc7 0%,#3b6ea5 50%,#2f5b8a 51%,#2f5b8a 100%);
    border-bottom:3px solid #22456b; }
  #header h1 { margin:0; font-size:30px; letter-spacing:-1px; text-shadow:1px 1px 2px #1c3a5a; }
  #header h1 a { color:#fff; text-decoration:none; }
  #header h1 .cart { color:#ffd24d; }
  #header .tagline { font-size:12px; color:#d6e4f3; margin-top:3px; }
  #header .searchbox { float:right; margin-top:8px; }
  #header .searchbox input[type=text] { width:180px; padding:4px; border:1px solid #1c3a5a; }
  #header .searchbox .btn { padding:4px 10px; border:1px solid #1c3a5a; cursor:pointer; color:#333;
    background:-webkit-linear-gradient(top,#fefefe,#dcdcdc); background:linear-gradient(to bottom,#fefefe,#dcdcdc); }
  #nav { background:#2f5b8a; padding:0 10px; border-bottom:1px solid #fff; }
  #nav a { display:inline-block; padding:8px 16px; color:#eaf2fb; text-decoration:none; font-weight:bold; font-size:12px; border-right:1px solid #3b6ea5; }
  #nav a:hover { background:#224a73; }
  #nav a.on { background:#ff7a18; }
  #main { padding:14px; }
  #side { width:150px; float:left; }
  #side .box { border:1px solid #c5d0db; border-radius:6px; overflow:hidden; margin-bottom:12px; }
  #side .box .ttl { background:-webkit-linear-gradient(top,#5a8fc7,#3b6ea5); background:linear-gradient(to bottom,#5a8fc7,#3b6ea5); color:#fff; font-weight:bold; padding:7px 10px; }
  #side ul { list-style:none; margin:0; padding:0; background:#fff; }
  #side li a { display:block; padding:6px 10px; color:#345; text-decoration:none; border-bottom:1px solid #eef2f6; }
  #side li a:hover { background:#eef4fa; color:#2f5b8a; }
  #side li a.on { background:#eef4fa; color:#2f5b8a; font-weight:bold; }
  #content { margin-left:166px; }
  .secttl { font-size:14px; font-weight:bold; color:#2f5b8a; border-bottom:2px solid #3b6ea5; padding-bottom:5px; margin-bottom:10px; }
  .card { width:168px; min-height:168px; float:left; margin:0 9px 9px 0; padding:10px; border:1px solid #cdd8e3; border-radius:5px; background:#fff; -webkit-box-shadow:0 1px 2px rgba(0,0,0,0.08); box-shadow:0 1px 2px rgba(0,0,0,0.08); }
  .card .thumb { height:70px; border:1px solid #e3e9ef; border-radius:4px; margin-bottom:8px; text-align:center; line-height:70px; color:#9fb2c4; font-size:11px; font-weight:bold;
    background:-webkit-linear-gradient(top,#f7fafc,#e7eef4); background:linear-gradient(to bottom,#f7fafc,#e7eef4); }
  .card .thumb a { color:#9fb2c4; text-decoration:none; display:block; }
  .card .nm { font-weight:bold; color:#234; height:32px; overflow:hidden; line-height:16px; }
  .card .nm a { color:#234; text-decoration:none; }
  .card .pr { color:#d2461e; font-weight:bold; font-size:14px; margin-top:6px; overflow:hidden; }
  .card .pr .won { font-size:11px; color:#888; font-weight:normal; }
  .card .by { clear:both; font-size:11px; color:#9aa; margin-top:8px; }
  .btn-buy { padding:4px 10px; font-size:11px; cursor:pointer; color:#fff; border:1px solid #b85e12; border-radius:3px;
    background:-webkit-linear-gradient(top,#ff9a3d,#ff7a18); background:linear-gradient(to bottom,#ff9a3d,#ff7a18); }
  .btn-cart { padding:4px 10px; font-size:11px; cursor:pointer; color:#234; border:1px solid #8aa; border-radius:3px;
    background:-webkit-linear-gradient(top,#fff,#e3e9ef); background:linear-gradient(to bottom,#fff,#e3e9ef); }
  .card .buy { float:right; padding:3px 9px; font-size:11px; cursor:pointer; color:#fff; border:1px solid #b85e12; border-radius:3px;
    background:-webkit-linear-gradient(top,#ff9a3d,#ff7a18); background:linear-gradient(to bottom,#ff9a3d,#ff7a18); }
  .panel { border:1px solid #c5d0db; border-radius:6px; padding:16px 18px; margin-bottom:14px; background:#fff; -webkit-box-shadow:0 1px 3px rgba(0,0,0,0.12); box-shadow:0 1px 3px rgba(0,0,0,0.12); }
  table.form { border-collapse:collapse; }
  table.form td { padding:7px 10px; }
  table.form td.lbl { color:#667; width:110px; }
  table.list { width:100%; border-collapse:collapse; background:#fff; }
  table.list th { background:#eef4fa; color:#456; padding:8px; border-bottom:2px solid #c5d0db; text-align:left; }
  table.list td { padding:8px; border-bottom:1px solid #eef2f6; }
  .msg { padding:10px 14px; border-radius:5px; margin-bottom:12px; }
  .msg.ok { background:#e8f5e9; border:1px solid #a5d6a7; color:#2e7d32; }
  .msg.err { background:#fdecea; border:1px solid #f5b1ab; color:#c62828; }
  .empty { padding:40px; text-align:center; color:#9aa; }
  .reco { border:1px solid #cdd8e3; border-radius:5px; background:#f7fafc; padding:8px 12px; margin-bottom:12px; }
  .reco .reco-ttl { font-weight:bold; color:#2f5b8a; margin-bottom:6px; }
  .reco .reco-list { list-style:none; margin:0; padding:0; }
  .reco .reco-item { display:inline-block; margin:0 14px 4px 0; font-size:11px; }
  .reco .reco-item a { color:#234; text-decoration:none; font-weight:bold; }
  .reco .reco-item .reco-pr { color:#d2461e; margin-left:4px; }
  .clear { clear:both; }
  #footer { clear:both; margin-top:10px; padding:14px; border-top:3px solid #3b6ea5; background:#f3f6f9; color:#788; font-size:11px; text-align:center; line-height:1.7; }
</style>
