<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1" />
  <title>403 | 접근 권한이 없습니다</title>
  <style>
    :root{
      --bg: #fffdf7;
      --card: #ffffff;
      --text: #111;
      --muted: rgba(17,17,17,.65);
      --line: rgba(0,0,0,.10);
      --shadow: 0 18px 40px rgba(0,0,0,.10);
      --brand: #ffcc00;
      --brand2:#ffb300;
    }
    body{
      margin:0;
      min-height:100vh;
      display:flex;
      align-items:center;
      justify-content:center;
      background: radial-gradient(900px 520px at 20% 10%, rgba(255,204,0,.22), transparent 60%),
                  radial-gradient(900px 520px at 90% 40%, rgba(255,179,0,.18), transparent 55%),
                  var(--bg);
      color:var(--text);
      font-family:system-ui,-apple-system,BlinkMacSystemFont,"Segoe UI",sans-serif;
    }
    .box{
      text-align:center;
      padding:44px 32px;
      border-radius:16px;
      background:var(--card);
      border:1px solid var(--line);
      box-shadow:var(--shadow);
      max-width:460px;
      width:92%;
      box-sizing:border-box;
    }
    .badge{
      display:inline-block;
      font-weight:800;
      font-size:12px;
      letter-spacing:.6px;
      padding:6px 10px;
      border-radius:999px;
      background:rgba(255,204,0,.25);
      border:1px solid rgba(255,204,0,.45);
      margin-bottom:10px;
    }
    h1{
      font-size:56px;
      margin:6px 0 10px;
      letter-spacing:1px;
      line-height:1;
    }
    p{
      color:var(--muted);
      line-height:1.6;
      margin:0 0 22px;
    }
    .btns{
      display:flex;
      gap:10px;
      justify-content:center;
      flex-wrap:wrap;
      margin-top:6px;
    }
    .btns a{
      display:inline-block;
      padding:11px 16px;
      border-radius:12px;
      text-decoration:none;
      font-weight:800;
      border:1px solid var(--line);
      background:#fff;
      color:#111;
      transition: transform .08s ease;
    }
    .btns a:hover{ transform: translateY(-1px); }
    .btn-home{
      background:linear-gradient(180deg, var(--brand), var(--brand2));
      border-color:rgba(0,0,0,.06);
    }
  </style>
</head>
<body>
  <div class="box">
    <div class="badge">HURANG CHICKEN · HOF</div>
    <h1>403</h1>
    <p>
      이 페이지에 접근할 권한이 없습니다.<br/>
      로그인 상태를 확인하거나 메인으로 이동해주세요.
    </p>
    <div class="btns">
      <a class="btn-home" href="<c:url value='/main.do'/>">메인으로</a>
      <a href="javascript:history.back();">이전으로</a>
    </div>
  </div>
</body>
</html>