<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<section class="section hr-holiday">
  <div class="wrap">

    <div class="board-head">
      <h2 class="h2">휴무달력</h2>
      <p class="p">방문 전 휴무일을 확인해주세요.</p>
    </div>

    <div class="board-card" style="padding:16px;">

      <!-- 달력 헤더 -->
      <div class="hr-calHead">
        <a class="hr-calNav" href="?ym=${prevYm}" aria-label="이전달">◀</a>
        <div class="hr-calTitle">${year}년 ${month}월</div>
        <a class="hr-calNav" href="?ym=${nextYm}" aria-label="다음달">▶</a>
      </div>

      <!-- 요일 -->
      <div class="hr-calWeek">
        <div>일</div><div>월</div><div>화</div><div>수</div><div>목</div><div>금</div><div>토</div>
      </div>

      <%
        Integer year = (Integer)request.getAttribute("year");
        Integer month = (Integer)request.getAttribute("month");

        // 가게 휴무(=TB_HOLIDAY)
        java.util.List<String> holidayYmdList = (java.util.List<String>)request.getAttribute("holidayYmdList");
        java.util.HashSet<String> closedSet = new java.util.HashSet<String>();
        if(holidayYmdList != null) closedSet.addAll(holidayYmdList);

        // 공휴일(=TB_PUBLIC_HOLIDAY)
        java.util.List<String> publicYmdList = (java.util.List<String>)request.getAttribute("publicYmdList");
        java.util.HashSet<String> publicSet = new java.util.HashSet<String>();
        if(publicYmdList != null) publicSet.addAll(publicYmdList);

        // 공휴일명 맵(선택) : 있으면 사용, 없으면 "공휴일"
        java.util.Map<String,String> publicNameMap =
          (java.util.Map<String,String>)request.getAttribute("publicNameMap");

        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.YEAR, year);
        cal.set(java.util.Calendar.MONTH, month-1);
        cal.set(java.util.Calendar.DAY_OF_MONTH, 1);

        int firstDow = cal.get(java.util.Calendar.DAY_OF_WEEK); // 1=일
        int lastDay = cal.getActualMaximum(java.util.Calendar.DAY_OF_MONTH);

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");

        // 오늘(yyyy-MM-dd)
        String todayYmd = sdf.format(new java.util.Date());

        out.write("<div class='hr-calDays'>");

        // 앞 빈칸
        for(int i=1;i<firstDow;i++){
          out.write("<div class='hr-calCell is-empty'></div>");
        }

        for(int d=1; d<=lastDay; d++){
          cal.set(java.util.Calendar.DAY_OF_MONTH, d);
          String ymd = sdf.format(cal.getTime());

          boolean isPublic = publicSet.contains(ymd);
          boolean isClosed = closedSet.contains(ymd);

          String cls = "hr-calCell";
          if(isPublic) cls += " is-public";
          if(isClosed) cls += " is-closed";

          String publicName = "공휴일";
          if(publicNameMap != null && publicNameMap.get(ymd) != null){
            publicName = publicNameMap.get(ymd);
          }

          // data-*에 넣을 값은 따옴표 깨짐 방지(간단 치환)
          String safePublicName = publicName == null ? ""
		    : publicName.replace("&", "&amp;")
		                .replace("<", "&lt;")
		                .replace(">", "&gt;")
		                .replace("\"", "&quot;")
		                .replace("'", "&#39;");
          String safeClosedName = "휴무"; // 필요하면 title로 확장 가능

          out.write("<div class='"+cls+"'"
              + " data-ymd='"+ymd+"'"
              + " data-public='"+(isPublic ? "Y" : "N")+"'"
              + " data-public-name='"+(isPublic ? safePublicName : "")+"'"
              + " data-closed='"+(isClosed ? "Y" : "N")+"'"
              + " data-closed-name='"+(isClosed ? safeClosedName : "")+"'"
              + ">");

          out.write("<div class='hr-calDayNum'>"+d+"</div>");

          // 표시: 공휴일/휴무 둘 다면 둘 다 보여줌
          if(isPublic){
            out.write("<span class='hr-calDot hr-calDot--public'></span>");
            out.write("<div class='hr-calLabel hr-calLabel--public'>"+safePublicName+"</div>");
          }
          if(isClosed){
            out.write("<span class='hr-calDot'></span>");
            out.write("<div class='hr-calLabel hr-calLabel--closed'>휴무</div>");
          }

          out.write("</div>");
        }

        out.write("</div>");
      %>

      <!-- 범례 -->
      <div class="hr-calLegend">
        <span class="hr-calLegendItem">
          <span class="hr-calLegendDot hr-calLegendDot--public"></span> 공휴일
        </span>
        <span class="hr-calLegendItem">
          <span class="hr-calLegendDot hr-calLegendDot--closed"></span> 매장 휴무
        </span>
      </div>

    </div>
  </div>
</section>
