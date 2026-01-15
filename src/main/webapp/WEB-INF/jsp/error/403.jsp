<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8" />
  <title>404 | 페이지를 찾을 수 없음</title>
  <style>
    body{
      margin:0;
      height:100vh;
      display:flex;
      align-items:center;
      justify-content:center;
      background:#111;
      color:#fff;
      font-family:system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;
    }
    .box{
      text-align:center;
      padding:48px 32px;
      border-radius:14px;
      background:rgba(255,255,255,.06);
      box-shadow:0 20px 40px rgba(0,0,0,.35);
      max-width:420px;
      width:90%;
    }
    h1{
      font-size:64px;
      margin:0 0 12px;
      letter-spacing:2px;
    }
    p{
      opacity:.85;
      line-height:1.6;
      margin:0 0 28px;
    }
    .btns a{
      display:inline-block;
      padding:10px 18px;
      border-radius:10px;
      text-decoration:none;
      font-weight:600;
      margin:0 6px;
    }
    .btn-home{
      background:#ffcc00;
      color:#111;
    }
    .btn-back{
      background:#fff;
      color:#111;
    }
  </style>
</head>
<body>
  <div class="box">
    <h1>404</h1>
    <p>
      요청하신 페이지를 찾을 수 없습니다.<br/>
      주소가 잘못되었거나 삭제된 페이지일 수 있습니다.
    </p>
    <div class="btns">
      <a class="btn-home" href="<c:url value='/main.do'/>">메인으로</a>
      <a class="btn-back" href="javascript:history.back();">이전으로</a>
    </div>
  </div>
</body>
</html>
