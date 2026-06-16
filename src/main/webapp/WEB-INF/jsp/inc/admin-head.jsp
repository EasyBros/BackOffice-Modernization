<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<style type="text/css">
  body { margin:0; padding:0; font-family: Verdana,"Malgun Gothic",Arial,sans-serif; font-size:12px; color:#2b2f33; background:#eef0f2; }
  a { color:#2f5b8a; }
  #adm-wrap { width:1000px; margin:0 auto; background:#fff; min-height:600px; border-left:1px solid #c9ced3; border-right:1px solid #c9ced3; }
  #adm-header { padding:14px 20px; color:#fff; background:#2b323c; border-bottom:3px solid #1c222b; }
  #adm-header h1 { margin:0; font-size:20px; letter-spacing:-0.5px; }
  #adm-header h1 a { color:#fff; text-decoration:none; }
  #adm-header .who { float:right; font-size:11px; color:#aeb7c2; margin-top:6px; }
  #adm-header .who a { color:#ffd24d; text-decoration:none; }
  #adm-nav { background:#39414d; padding:0 12px; }
  #adm-nav a { display:inline-block; padding:9px 16px; color:#d7dde4; text-decoration:none; font-weight:bold; font-size:12px; }
  #adm-nav a:hover { background:#2b323c; }
  #adm-nav a.on { background:#ff7a18; color:#fff; }
  #adm-main { padding:16px 20px; }
  .secttl { font-size:14px; font-weight:bold; color:#2f5b8a; border-bottom:2px solid #3b6ea5; padding-bottom:5px; margin-bottom:10px; }
  .panel { border:1px solid #c9ced3; border-radius:6px; padding:16px 18px; margin-bottom:14px; background:#fff; box-shadow:0 1px 3px rgba(0,0,0,0.10); }
  table.form { border-collapse:collapse; }
  table.form td { padding:7px 10px; }
  table.form td.lbl { color:#667; width:120px; }
  table.list { width:100%; border-collapse:collapse; background:#fff; }
  table.list th { background:#eef4fa; color:#456; padding:8px; border-bottom:2px solid #c5d0db; text-align:left; }
  table.list td { padding:8px; border-bottom:1px solid #eef2f6; }
  .msg { padding:10px 14px; border-radius:5px; margin-bottom:12px; }
  .msg.ok { background:#e8f5e9; border:1px solid #a5d6a7; color:#2e7d32; }
  .msg.err { background:#fdecea; border:1px solid #f5b1ab; color:#c62828; }
  .empty { padding:30px; text-align:center; color:#9aa; }
  .btn-buy { padding:4px 10px; font-size:11px; cursor:pointer; color:#fff; border:1px solid #b85e12; border-radius:3px; background:#ff7a18; }
  .btn-cart { padding:4px 10px; font-size:11px; cursor:pointer; color:#234; border:1px solid #8aa; border-radius:3px; background:#e3e9ef; }
  .kpi { display:inline-block; width:200px; margin:0 10px 10px 0; padding:14px; border:1px solid #c9ced3; border-radius:6px; background:#f7fafc; vertical-align:top; }
  .kpi .k-lbl { color:#789; font-size:11px; }
  .kpi .k-val { color:#d2461e; font-weight:bold; font-size:20px; margin-top:4px; }
  .bar { display:inline-block; height:12px; background:#3b6ea5; border-radius:2px; vertical-align:middle; }
  #adm-footer { clear:both; padding:12px 20px; border-top:2px solid #c9ced3; background:#f3f6f9; color:#889; font-size:11px; text-align:center; }
</style>
