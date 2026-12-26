(function () {
  'use strict';

  var wrap = document.querySelector('.hr-gameWrap');
  if (!wrap) return;

  var elGuestAutoMsg = document.getElementById('guestAutoMsg');
  var elMyBestRankVal = document.getElementById('myBestRankVal');

  var START_URL = wrap.getAttribute('data-start-url');
  var SCORE_URL = wrap.getAttribute('data-score-url');

  var viewport = document.getElementById('gameViewport');
  var canvas = document.getElementById('fryCanvas');
  var ctx = canvas ? canvas.getContext('2d') : null;
  if (!canvas || !ctx) return;

  var elStage = document.getElementById('gameStage');
  var elScore = document.getElementById('gameScore');
  var elTime = document.getElementById('gameTime');
  var elTimeBox = document.getElementById('hudTimeBox');
  var elLives = document.getElementById('gameLives');
  var elMult = document.getElementById('gameMultBadge');
  var elBuff = document.getElementById('gameBuffBanner');

  var elStartOverlay = document.getElementById('gameStartOverlay');
  var elOverOverlay = document.getElementById('gameOverOverlay');
  var elClearOverlay = document.getElementById('stageClearOverlay');
  var elClearMain = document.getElementById('clearMainText');
  var elClearNext = document.getElementById('clearNextText');

  var btnStart = document.getElementById('btnGameStart');
  var btnRetry = document.getElementById('btnGameRetry');
  var btnHit = document.getElementById('btnGameHit');

  var elOverReason = document.getElementById('overReasonBadge');
  var elOverScore = document.getElementById('overScore');
  var elOverMeta = document.getElementById('overMeta');
  var elOverRank = document.getElementById('overRankInfo');
  var elMemberMsg = document.getElementById('memberSaveMsg');
  var elRankTbody = document.getElementById('rankTbody');
  var elMyBestPill = document.getElementById('myBestPill');
  var elMyBestVal = document.getElementById('myBestScoreVal');

  var BUFFS = [
    { id: 'normal', label: '', mult: 1.0, speedMul: 1.0, emoji: '🍗', ring: '#ff922b' },
    { id: 'seafood', label: '🦀 제철 해산물 찬스 x2.0', mult: 2.0, speedMul: 1.0, emoji: '🦀', ring: '#ff6b6b' },
    { id: 'gold', label: '✨ 황금 조각 찬스 x1.5', mult: 1.5, speedMul: 1.0, emoji: '🍗', ring: '#ffd43b' },
    { id: 'spicy', label: '🔥 매운 소스 가속 x1.3', mult: 1.3, speedMul: 1.24, emoji: '🔥', ring: '#ff4d4d' }
  ];

  var width = 360;
  var height = 400;
  var dpr = 1;

  var bubbles = [];
  var particles = [];
  var popups = [];
  var rings = [];

  var state = {
    mode: 'idle',
    stage: 1,
    score: 0,
    lives: 3,
    combo: 0,
    maxCombo: 0,
    hitsInStage: 0,
    goalInStage: 3,
    timeLeft: 15.0,
    lastTimeText: '',
    pos: 0.5,
    dir: 1,
    speed: 0.90,
    goodStart: 0.30,
    goodWidth: 0.40,
    perfStart: 0.44,
    perfWidth: 0.12,
    buff: BUFFS[0],
    startedAtMs: 0,
    lastFrameMs: 0,
    elapsedSec: 0,
    shakeTime: 0,
    missFlash: 0,
    hitPop: 0,
    countdownTimers: []
  };

  function clearCountdownTimers() {
    for (var i = 0; i < state.countdownTimers.length; i++) {
      clearTimeout(state.countdownTimers[i]);
    }
    state.countdownTimers = [];
  }

  function initBubbles() {
    bubbles = [];
    for (var i = 0; i < 24; i++) {
      bubbles.push({
        x: Math.random() * width,
        y: height * 0.38 + Math.random() * (height * 0.62),
        r: 2 + Math.random() * 5.5,
        vy: 26 + Math.random() * 52,
        wobble: Math.random() * Math.PI * 2,
        alpha: 0.25 + Math.random() * 0.42
      });
    }
  }

  function resizeCanvas() {
    var rect = viewport.getBoundingClientRect();
    width = Math.max(280, Math.round(rect.width));
    height = Math.max(320, Math.round(rect.height));
    dpr = Math.min(window.devicePixelRatio || 1, 2);

    canvas.width = Math.round(width * dpr);
    canvas.height = Math.round(height * dpr);
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

    if (bubbles.length === 0) initBubbles();
  }

  function getTrackMetrics() {
    var padX = Math.max(22, Math.round(width * 0.08));
    var trackW = width - padX * 2;
    var trackH = 44;
    var trackY = Math.round(height * 0.63);
    return { x: padX, y: trackY, w: trackW, h: trackH };
  }

  function rollBuff() {
    var r = Math.random();
    if (r < 0.14) state.buff = BUFFS[1];
    else if (r < 0.30) state.buff = BUFFS[2];
    else if (r < 0.46) state.buff = BUFFS[3];
    else state.buff = BUFFS[0];

    elMult.textContent = 'x' + state.buff.mult.toFixed(1);
    if (state.buff.label) {
      elBuff.textContent = state.buff.label;
      elBuff.classList.add('is-on');
    } else {
      elBuff.textContent = '';
      elBuff.classList.remove('is-on');
    }
  }

  function updateZones() {
    var center = 0.24 + Math.random() * 0.52;
    var gw = Math.max(0.20, 0.40 - (state.stage - 1) * 0.032);
    var pw = Math.max(0.068, 0.128 - (state.stage - 1) * 0.01);

    var gs = Math.max(0.04, Math.min(0.96 - gw, center - gw / 2));
    var ps = gs + (gw - pw) / 2;

    state.goodStart = gs;
    state.goodWidth = gw;
    state.perfStart = ps;
    state.perfWidth = pw;
  }

  function renderHud(forceTime) {
    elStage.textContent = String(state.stage);
    elScore.textContent = state.score.toLocaleString('ko-KR');
    elLives.textContent = state.lives > 0 ? new Array(state.lives + 1).join('🍗') : '✕';

    var tText = Math.max(0, state.timeLeft).toFixed(1) + 's';
    if (forceTime || tText !== state.lastTimeText) {
      state.lastTimeText = tText;
      elTime.textContent = tText;
      elTimeBox.classList.toggle('is-danger', state.timeLeft <= 4.0);
    }
  }

  function spawnSplash(cx, cy, type) {
    var count = type === 'perfect' ? 18 : (type === 'good' ? 11 : 14);
    for (var i = 0; i < count; i++) {
      var ang = Math.random() * Math.PI * 2;
      var spd = type === 'miss' ? (35 + Math.random() * 75) : (70 + Math.random() * 150);
      var color = '#ffe066';
      if (type === 'good') color = (i % 2 === 0) ? '#51cf66' : '#ffd43b';
      else if (type === 'perfect') color = (i % 3 === 0) ? '#ffffff' : '#ffb703';
      else color = (i % 2 === 0) ? '#3b2416' : '#ff595e';

      particles.push({
        x: cx,
        y: cy,
        vx: Math.cos(ang) * spd,
        vy: Math.sin(ang) * spd - (type === 'miss' ? 45 : 75),
        r: type === 'miss' ? (4 + Math.random() * 5) : (2.5 + Math.random() * 4),
        life: 0.55 + Math.random() * 0.25,
        maxLife: 0.8,
        color: color,
        gravity: type === 'miss' ? -30 : 320
      });
    }
    if (particles.length > 50) {
      particles.splice(0, particles.length - 50);
    }

    rings.push({
      x: cx,
      y: cy,
      r: 12,
      maxR: type === 'perfect' ? 68 : 48,
      life: 0.34,
      maxLife: 0.34,
      color: type === 'perfect' ? '#ffe066' : (type === 'good' ? '#51cf66' : '#ff595e')
    });
  }

  function spawnPopup(cx, cy, text, subText, color) {
    popups.push({
      x: cx,
      y: cy - 42,
      text: text,
      subText: subText || '',
      color: color,
      life: 0.85,
      maxLife: 0.85
    });
  }

  function triggerMissFx(cx, cy) {
    state.shakeTime = 0.36;
    state.missFlash = 0.52;
    spawnSplash(cx, cy, 'miss');
    spawnPopup(cx, cy, 'MISS!', '탔어요 🔥', '#ff595e');

    viewport.classList.remove('is-shake');
    void viewport.offsetWidth;
    viewport.classList.add('is-shake');

    if (navigator.vibrate) {
      try { navigator.vibrate(90); } catch (e) {}
    }
  }

  function startGame() {
    clearCountdownTimers();

    state.mode = 'playing';
    state.stage = 1;
    state.score = 0;
    state.lives = 3;
    state.combo = 0;
    state.maxCombo = 0;
    state.hitsInStage = 0;
    state.goalInStage = 3;
    state.timeLeft = 15.0;
    state.lastTimeText = '';
    state.pos = 0.05;
    state.dir = 1;
    state.speed = 0.90;
    state.startedAtMs = Date.now();
    state.shakeTime = 0;
    state.missFlash = 0;
    state.hitPop = 0;
    particles = [];
    popups = [];
    rings = [];

    elStartOverlay.classList.add('is-hidden');
    elOverOverlay.classList.add('is-hidden');
    elClearOverlay.classList.add('is-hidden');
    btnHit.disabled = false;

    rollBuff();
    updateZones();
    renderHud(true);

    fetch(START_URL, { method: 'GET', credentials: 'same-origin' }).catch(function () {});
  }

  function startStageClearCountdown() {
    state.mode = 'countdown';
    btnHit.disabled = true;
    clearCountdownTimers();

    var bonus = Math.round(state.timeLeft * 25);
    var nextStage = state.stage + 1;
    state.score += bonus;
    renderHud(true);

    elClearOverlay.classList.remove('is-hidden');
    elClearMain.textContent = 'CLEAR! +' + bonus;
    elClearNext.textContent = 'STAGE ' + nextStage + ' 예고 · 기름 화력 UP & 시간 충전';

    state.countdownTimers.push(setTimeout(function () {
      elClearMain.textContent = '3';
      elClearNext.textContent = 'STAGE ' + nextStage + ' 준비하세요';
    }, 650));

    state.countdownTimers.push(setTimeout(function () {
      elClearMain.textContent = '2';
    }, 1150));

    state.countdownTimers.push(setTimeout(function () {
      elClearMain.textContent = '1';
    }, 1650));

    state.countdownTimers.push(setTimeout(function () {
      elClearMain.textContent = 'GO!';
      state.stage = nextStage;
      state.hitsInStage = 0;
      state.goalInStage = Math.min(6, 3 + Math.floor((state.stage - 1) / 2));
      state.timeLeft = Math.max(10.0, 15.0 - (state.stage - 1) * 0.6);
      state.speed = 0.90 + (state.stage - 1) * 0.14;
      state.pos = 0.05;
      state.dir = 1;

      rollBuff();
      updateZones();
      renderHud(true);

      setTimeout(function () {
        elClearOverlay.classList.add('is-hidden');
        state.mode = 'playing';
        btnHit.disabled = false;
      }, 160);
    }, 2150));
  }

  function handleHit() {
    if (state.mode !== 'playing') return;

    var tr = getTrackMetrics();
    var cx = tr.x + state.pos * tr.w;
    var cy = tr.y + tr.h * 0.5;

    var p = state.pos;
    var inPerfect = (p >= state.perfStart && p <= state.perfStart + state.perfWidth);
    var inGood = (p >= state.goodStart && p <= state.goodStart + state.goodWidth);

    if (inPerfect) {
      state.combo += 1;
      if (state.combo > state.maxCombo) state.maxCombo = state.combo;
      var pt = Math.round((200 + state.combo * 25) * state.buff.mult);
      state.score += pt;
      state.hitsInStage += 1;
      state.hitPop = 1.0;

      spawnSplash(cx, cy, 'perfect');
      spawnPopup(cx, cy, 'PERFECT! +' + pt, state.combo > 1 ? state.combo + ' COMBO 🔥' : '황금 바삭!', '#ffe066');
      afterGoodHit();
    } else if (inGood) {
      state.combo += 1;
      if (state.combo > state.maxCombo) state.maxCombo = state.combo;
      var ptG = Math.round((110 + state.combo * 15) * state.buff.mult);
      state.score += ptG;
      state.hitsInStage += 1;
      state.hitPop = 0.7;

      spawnSplash(cx, cy, 'good');
      spawnPopup(cx, cy, 'GOOD! +' + ptG, state.combo > 1 ? state.combo + ' COMBO' : '', '#69db7c');
      afterGoodHit();
    } else {
      state.combo = 0;
      state.lives -= 1;
      renderHud(true);
      triggerMissFx(cx, cy);

      if (state.lives <= 0) {
        setTimeout(function () {
          finishGame('기회 소진');
        }, 280);
        return;
      }
      updateZones();
    }
  }

  function afterGoodHit() {
    renderHud(true);
    if (state.hitsInStage >= state.goalInStage) {
      startStageClearCountdown();
    } else {
      rollBuff();
      updateZones();
    }
  }

function renderLeaderboard(rows) {
    if (!elRankTbody || !Array.isArray(rows)) return;
    if (rows.length === 0) {
      elRankTbody.innerHTML = '<tr><td colspan="4" class="hr-rankEmpty">아직 등록된 기록이 없습니다.</td></tr>';
      return;
    }
    elRankTbody.textContent = '';
    rows.forEach(function (row, idx) {
      var tr = document.createElement('tr');
      if (idx === 0) tr.className = 'is-rank-1';
      else if (idx === 1) tr.className = 'is-rank-2';
      else if (idx === 2) tr.className = 'is-rank-3';

      var tdRank = document.createElement('td');
      tdRank.className = 'hr-rankNum';
      var badge = document.createElement('span');
      badge.className = 'hr-rankBadge' + (idx === 0 ? ' is-gold' : (idx === 1 ? ' is-silver' : (idx === 2 ? ' is-bronze' : '')));
      badge.textContent = String(idx + 1);
      tdRank.appendChild(badge);

      var tdNick = document.createElement('td');
      tdNick.className = 'hr-rankNick';
      tdNick.appendChild(document.createTextNode(row.nickname || ''));
      if (row.memberYn === 'Y') {
        var tag = document.createElement('span');
        tag.className = 'hr-memberTag';
        tag.textContent = '회원';
        tdNick.appendChild(tag);
      }

      var tdScore = document.createElement('td');
      tdScore.className = 'hr-rankScore';
      tdScore.textContent = Number(row.score || 0).toLocaleString('ko-KR');

      var tdDate = document.createElement('td');
      tdDate.className = 'hr-rankDate';
      tdDate.textContent = row.regDt || '';

      tr.appendChild(tdRank);
      tr.appendChild(tdNick);
      tr.appendChild(tdScore);
      tr.appendChild(tdDate);
      elRankTbody.appendChild(tr);
    });
  }

  function finishGame(reason) {
    if (state.mode === 'over') return;
    state.mode = 'over';
    btnHit.disabled = true;
    clearCountdownTimers();

    var playTimeMs = Math.max(1500, Date.now() - state.startedAtMs);

    elOverReason.textContent = '🏁 ' + reason;
    elOverScore.textContent = state.score.toLocaleString('ko-KR') + '점';
    elOverMeta.textContent = 'STAGE ' + state.stage + ' 도달 · 최대 콤보 ' + state.maxCombo;
    elOverRank.textContent = '기록 확인 중...';
    if (elMemberMsg) elMemberMsg.textContent = '';
    if (elGuestAutoMsg) elGuestAutoMsg.textContent = '';
    elOverOverlay.classList.remove('is-hidden');

    var body = new URLSearchParams();
    body.append('score', String(state.score));
    body.append('playTimeMs', String(playTimeMs));
    body.append('stage', String(state.stage));

    fetch(SCORE_URL, {
      method: 'POST',
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
      body: body.toString(),
      credentials: 'same-origin'
    })
      .then(function (r) { return r.json(); })
      .then(function (res) {
        if (!res || !res.ok) {
          elOverRank.textContent = (res && res.message) ? res.message : '기록을 확인할 수 없습니다.';
          return;
        }
        elOverRank.textContent = '현재 전체 순위: ' + res.expectedRank + '위';

        if (res.topScores) {
          renderLeaderboard(res.topScores);
        }

        if (res.loggedIn) {
          if (res.myScore && elMyBestPill && elMyBestVal) {
            elMyBestVal.textContent = Number(res.myScore.score || 0).toLocaleString('ko-KR');
            if (elMyBestRankVal && res.myScore.rank) {
              elMyBestRankVal.textContent = ' · 전체 ' + res.myScore.rank + '위';
            }
            elMyBestPill.classList.remove('is-hidden');
          }
          if (elMemberMsg) {
            elMemberMsg.textContent = res.newBest
              ? '🎉 신기록 달성! 내 최고 기록이 갱신되었습니다.'
              : '내 최고 기록이 유지되었습니다.';
          }
        } else if (elGuestAutoMsg) {
          if (res.guestSaved && res.guestNickname) {
            elGuestAutoMsg.textContent = '🎉 "' + res.guestNickname + '"(으)로 랭킹에 자동 등록되었어요!';
          } else {
            elGuestAutoMsg.textContent = '';
          }
        }
      })
      .catch(function () {
        elOverRank.textContent = '네트워크 오류로 기록 전송에 실패했습니다.';
      });
  }

  /* =========================
   * 60fps 튀김기 캔버스 렌더링
   * ========================= */
  function roundRectPath(x, y, w, h, r) {
    var rad = Math.min(r, w / 2, h / 2);
    ctx.beginPath();
    ctx.moveTo(x + rad, y);
    ctx.arcTo(x + w, y, x + w, y + h, rad);
    ctx.arcTo(x + w, y + h, x, y + h, rad);
    ctx.arcTo(x, y + h, x, y, rad);
    ctx.arcTo(x, y, x + w, y, rad);
    ctx.closePath();
  }

  function updateSimulation(dt) {
    state.elapsedSec += dt;

    if (state.shakeTime > 0) state.shakeTime = Math.max(0, state.shakeTime - dt);
    if (state.missFlash > 0) state.missFlash = Math.max(0, state.missFlash - dt * 1.45);
    if (state.hitPop > 0) state.hitPop = Math.max(0, state.hitPop - dt * 3.8);

    var oilTop = height * 0.34;
    for (var i = 0; i < bubbles.length; i++) {
      var b = bubbles[i];
      b.y -= b.vy * dt;
      b.x += Math.sin(state.elapsedSec * 2.5 + b.wobble) * 14 * dt;
      if (b.y < oilTop) {
        b.y = height + 8 + Math.random() * 20;
        b.x = Math.random() * width;
        b.r = 2 + Math.random() * 5.5;
      }
    }

    for (var pIdx = particles.length - 1; pIdx >= 0; pIdx--) {
      var pt = particles[pIdx];
      pt.life -= dt;
      if (pt.life <= 0) {
        particles.splice(pIdx, 1);
        continue;
      }
      pt.vy += pt.gravity * dt;
      pt.x += pt.vx * dt;
      pt.y += pt.vy * dt;
    }

    for (var rIdx = rings.length - 1; rIdx >= 0; rIdx--) {
      var rg = rings[rIdx];
      rg.life -= dt;
      if (rg.life <= 0) {
        rings.splice(rIdx, 1);
        continue;
      }
      var prog = 1 - rg.life / rg.maxLife;
      rg.r = 12 + (rg.maxR - 12) * prog;
    }

    for (var tIdx = popups.length - 1; tIdx >= 0; tIdx--) {
      var pop = popups[tIdx];
      pop.life -= dt;
      if (pop.life <= 0) {
        popups.splice(tIdx, 1);
        continue;
      }
      pop.y -= 44 * dt;
    }

    if (state.mode === 'idle') {
      state.pos += state.dir * 0.32 * dt;
      if (state.pos >= 0.88) { state.pos = 0.88; state.dir = -1; }
      else if (state.pos <= 0.12) { state.pos = 0.12; state.dir = 1; }
      return;
    }

    if (state.mode !== 'playing') return;

    state.timeLeft -= dt;
    if (state.timeLeft <= 0) {
      state.timeLeft = 0;
      renderHud(true);
      finishGame('TIME OVER');
      return;
    }

    var v = state.speed * state.buff.speedMul;
    state.pos += state.dir * v * dt;
    if (state.pos >= 1) {
      state.pos = 1;
      state.dir = -1;
    } else if (state.pos <= 0) {
      state.pos = 0;
      state.dir = 1;
    }

    renderHud(false);
  }

  function drawScene() {
    var t = state.elapsedSec;
    ctx.save();

    if (state.shakeTime > 0) {
      var mag = (state.shakeTime / 0.36) * 11;
      var sx = (Math.random() * 2 - 1) * mag;
      var sy = (Math.random() * 2 - 1) * mag * 0.6;
      ctx.translate(sx, sy);
    }

    // 1) 튀김기 내부 배경
    var bgGrad = ctx.createLinearGradient(0, 0, 0, height);
    bgGrad.addColorStop(0, '#2a180d');
    bgGrad.addColorStop(0.38, '#4a2812');
    bgGrad.addColorStop(1, '#301708');
    ctx.fillStyle = bgGrad;
    ctx.fillRect(-16, -16, width + 32, height + 32);

    // 2) 뒤쪽 기름 물결
    var baseOilY = height * 0.34;
    ctx.beginPath();
    ctx.moveTo(-16, height + 20);
    for (var x1 = -16; x1 <= width + 24; x1 += 16) {
      var wy1 = baseOilY - 6 + Math.sin(x1 * 0.024 + t * 2.4) * 7 + Math.cos(x1 * 0.015 - t * 1.5) * 4;
      ctx.lineTo(x1, wy1);
    }
    ctx.lineTo(width + 24, height + 20);
    ctx.closePath();
    ctx.fillStyle = '#c8640a';
    ctx.fill();

    // 3) 앞쪽 황금 기름 물결
    var oilGrad = ctx.createLinearGradient(0, baseOilY, 0, height);
    oilGrad.addColorStop(0, '#ffd15c');
    oilGrad.addColorStop(0.28, '#ffa61a');
    oilGrad.addColorStop(0.75, '#e86f10');
    oilGrad.addColorStop(1, '#a93f06');

    ctx.beginPath();
    ctx.moveTo(-16, height + 20);
    for (var x2 = -16; x2 <= width + 24; x2 += 12) {
      var wy2 = baseOilY + 4 + Math.sin(x2 * 0.03 - t * 3.3) * 8 + Math.sin(x2 * 0.014 + t * 1.9) * 4;
      ctx.lineTo(x2, wy2);
    }
    ctx.lineTo(width + 24, height + 20);
    ctx.closePath();
    ctx.fillStyle = oilGrad;
    ctx.fill();

    ctx.beginPath();
    for (var x3 = 0; x3 <= width; x3 += 12) {
      var wy3 = baseOilY + 4 + Math.sin(x3 * 0.03 - t * 3.3) * 8 + Math.sin(x3 * 0.014 + t * 1.9) * 4;
      if (x3 === 0) ctx.moveTo(x3, wy3);
      else ctx.lineTo(x3, wy3);
    }
    ctx.strokeStyle = 'rgba(255, 250, 214, 0.72)';
    ctx.lineWidth = 3;
    ctx.stroke();

    // 4) 튀김 바스켓 철망
    ctx.save();
    ctx.strokeStyle = 'rgba(255, 240, 200, 0.11)';
    ctx.lineWidth = 1;
    var basketX = 18;
    var basketY = baseOilY + 28;
    var basketW = width - 36;
    var basketH = height - basketY - 18;
    for (var gx = basketX; gx <= basketX + basketW; gx += 22) {
      ctx.beginPath();
      ctx.moveTo(gx, basketY);
      ctx.lineTo(gx, basketY + basketH);
      ctx.stroke();
    }
    for (var gy = basketY; gy <= basketY + basketH; gy += 22) {
      ctx.beginPath();
      ctx.moveTo(basketX, gy);
      ctx.lineTo(basketX + basketW, gy);
      ctx.stroke();
    }
    ctx.restore();

    // 5) 기름 기포
    for (var i = 0; i < bubbles.length; i++) {
      var b = bubbles[i];
      ctx.beginPath();
      ctx.arc(b.x, b.y, b.r, 0, Math.PI * 2);
      ctx.fillStyle = 'rgba(255, 248, 214, ' + b.alpha + ')';
      ctx.fill();
      ctx.strokeStyle = 'rgba(255, 255, 255, ' + (b.alpha * 0.7) + ')';
      ctx.lineWidth = 1;
      ctx.stroke();
    }

    // 6) 목표 도트
    if (state.mode === 'playing' || state.mode === 'countdown') {
      var dotY = Math.round(height * 0.27);
      var dotGap = 16;
      var startDotX = width / 2 - ((state.goalInStage - 1) * dotGap) / 2;
      for (var d = 0; d < state.goalInStage; d++) {
        ctx.beginPath();
        ctx.arc(startDotX + d * dotGap, dotY, 5.5, 0, Math.PI * 2);
        if (d < state.hitsInStage) {
          ctx.fillStyle = '#ffd166';
          ctx.fill();
          ctx.strokeStyle = '#ffffff';
          ctx.lineWidth = 1.8;
          ctx.stroke();
        } else {
          ctx.fillStyle = 'rgba(255, 255, 255, 0.22)';
          ctx.fill();
        }
      }
      ctx.fillStyle = 'rgba(255, 244, 224, 0.92)';
      ctx.font = '800 12px system-ui, -apple-system, sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText('목표 ' + state.hitsInStage + ' / ' + state.goalInStage, width / 2, dotY - 14);
    }

    // 7) 타이밍 레일 + GOOD / PERFECT 존
    var tr = getTrackMetrics();
    roundRectPath(tr.x, tr.y, tr.w, tr.h, 22);
    ctx.fillStyle = 'rgba(28, 14, 6, 0.88)';
    ctx.fill();
    ctx.strokeStyle = '#fff3d1';
    ctx.lineWidth = 3;
    ctx.stroke();

    ctx.save();
    roundRectPath(tr.x + 2, tr.y + 2, tr.w - 4, tr.h - 4, 20);
    ctx.clip();

    // GOOD 존
    ctx.fillStyle = '#2ecc71';
    ctx.fillRect(tr.x + state.goodStart * tr.w, tr.y, state.goodWidth * tr.w, tr.h);

    // PERFECT 존
    var perfGrad = ctx.createLinearGradient(0, tr.y, 0, tr.y + tr.h);
    perfGrad.addColorStop(0, '#fff3bf');
    perfGrad.addColorStop(0.5, '#ffd43b');
    perfGrad.addColorStop(1, '#ff922b');
    ctx.fillStyle = perfGrad;
    ctx.fillRect(tr.x + state.perfStart * tr.w, tr.y, state.perfWidth * tr.w, tr.h);

    // PERFECT 존 경계선
    ctx.fillStyle = 'rgba(255, 255, 255, 0.75)';
    ctx.fillRect(tr.x + state.perfStart * tr.w, tr.y, 1.5, tr.h);
    ctx.fillRect(tr.x + (state.perfStart + state.perfWidth) * tr.w - 1.5, tr.y, 1.5, tr.h);
    ctx.restore();

    ctx.fillStyle = 'rgba(255, 248, 232, 0.94)';
    ctx.font = '800 11.5px system-ui, -apple-system, sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('초록 GOOD  ·  황금 PERFECT', width / 2, tr.y + tr.h + 21);

    // 8) 고대비 치킨 타이밍 마커 (선명한 기준선 + 크림 배지 + 다크 외곽선)
    var drumX = tr.x + state.pos * tr.w;
    var bobY = Math.sin(t * 7.5) * 2.5;
    var popLift = state.hitPop * 10;
    var badgeY = tr.y - 26 + bobY - popLift;
    var scale = 1 + state.hitPop * 0.22;

    // 8-1) 레일을 가로지르는 정밀 타이밍 기준선 (실제 판정 지점)
    ctx.save();
    ctx.fillStyle = '#231108';
    ctx.fillRect(drumX - 3.5, tr.y - 3, 7, tr.h + 6);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(drumX - 1.5, tr.y - 2, 3, tr.h + 4);
    ctx.restore();

    // 8-2) 레일 위쪽 고대비 치킨 배지 + 아래쪽 포인터 삼각형
    ctx.save();
    ctx.translate(drumX, badgeY);
    ctx.scale(scale, scale);

    // 그림자
    ctx.shadowColor = 'rgba(0, 0, 0, 0.48)';
    ctx.shadowBlur = 10;
    ctx.shadowOffsetY = 4;

    // 아래쪽 포인터 삼각형
    ctx.beginPath();
    ctx.moveTo(-7, 21);
    ctx.lineTo(7, 21);
    ctx.lineTo(0, 31);
    ctx.closePath();
    ctx.fillStyle = '#231108';
    ctx.fill();

    // 원형 크림-화이트 배경 + 두꺼운 다크 외곽선 (어떤 색 위에서도 100% 선명)
    ctx.beginPath();
    ctx.arc(0, 0, 23, 0, Math.PI * 2);
    ctx.fillStyle = '#fffdf7';
    ctx.fill();
    ctx.lineWidth = 4;
    ctx.strokeStyle = '#231108';
    ctx.stroke();

    // 내부 버프/포인트 링
    ctx.shadowColor = 'transparent';
    ctx.beginPath();
    ctx.arc(0, 0, 19, 0, Math.PI * 2);
    ctx.lineWidth = 2.5;
    ctx.strokeStyle = state.buff.ring || '#ff922b';
    ctx.stroke();

    // 치킨/버프 아이콘
    ctx.font = '26px system-ui, "Apple Color Emoji", "Segoe UI Emoji", sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(state.buff.emoji || '🍗', 0, 1.5);
    ctx.restore();

    // 9) 링 파동 + 파티클
    for (var rIdx = 0; rIdx < rings.length; rIdx++) {
      var rg = rings[rIdx];
      var rAlpha = Math.max(0, rg.life / rg.maxLife);
      ctx.beginPath();
      ctx.arc(rg.x, rg.y, rg.r, 0, Math.PI * 2);
      ctx.strokeStyle = rg.color;
      ctx.globalAlpha = rAlpha * 0.85;
      ctx.lineWidth = 3;
      ctx.stroke();
      ctx.globalAlpha = 1;
    }

    for (var pIdx = 0; pIdx < particles.length; pIdx++) {
      var pt = particles[pIdx];
      var pAlpha = Math.max(0, pt.life / pt.maxLife);
      ctx.globalAlpha = pAlpha;
      ctx.beginPath();
      ctx.arc(pt.x, pt.y, pt.r, 0, Math.PI * 2);
      ctx.fillStyle = pt.color;
      ctx.fill();
      ctx.globalAlpha = 1;
    }

    // 10) 플로팅 판정 텍스트
    for (var tIdx = 0; tIdx < popups.length; tIdx++) {
      var pop = popups[tIdx];
      var tAlpha = Math.max(0, pop.life / pop.maxLife);
      ctx.save();
      ctx.globalAlpha = tAlpha;
      ctx.textAlign = 'center';
      ctx.font = '900 18px system-ui, -apple-system, sans-serif';
      ctx.lineWidth = 4;
      ctx.strokeStyle = 'rgba(24, 12, 6, 0.85)';
      ctx.strokeText(pop.text, pop.x, pop.y);
      ctx.fillStyle = pop.color;
      ctx.fillText(pop.text, pop.x, pop.y);

      if (pop.subText) {
        ctx.font = '800 12.5px system-ui, -apple-system, sans-serif';
        ctx.lineWidth = 3;
        ctx.strokeText(pop.subText, pop.x, pop.y + 18);
        ctx.fillStyle = '#fff';
        ctx.fillText(pop.subText, pop.x, pop.y + 18);
      }
      ctx.restore();
    }

    // 11) 오답 시 붉은 경고 플래시
    if (state.missFlash > 0) {
      var flashGrad = ctx.createRadialGradient(
        width / 2, height / 2, width * 0.2,
        width / 2, height / 2, Math.max(width, height) * 0.72
      );
      flashGrad.addColorStop(0, 'rgba(255, 59, 48, 0)');
      flashGrad.addColorStop(1, 'rgba(220, 38, 38, ' + Math.min(0.65, state.missFlash) + ')');
      ctx.fillStyle = flashGrad;
      ctx.fillRect(-16, -16, width + 32, height + 32);
    }

    ctx.restore();
  }

  function loop(now) {
    if (!state.lastFrameMs) state.lastFrameMs = now;
    var dt = Math.min(0.05, (now - state.lastFrameMs) / 1000);
    state.lastFrameMs = now;

    updateSimulation(dt);
    drawScene();
    requestAnimationFrame(loop);
  }

  btnStart.addEventListener('click', function (e) {
    e.stopPropagation();
    startGame();
  });

  btnRetry.addEventListener('click', function (e) {
    e.stopPropagation();
    startGame();
  });

  btnHit.addEventListener('pointerdown', function (e) {
    e.preventDefault();
    e.stopPropagation();
    handleHit();
  });

  viewport.addEventListener('pointerdown', function (e) {
    if (state.mode !== 'playing') return;
    if (e.target && e.target.closest && e.target.closest('.hr-stageOverlay, .hr-clearOverlay')) {
      return;
    }
    e.preventDefault();
    handleHit();
  });

 document.addEventListener('keydown', function (e) {
    if (e.code !== 'Space' && e.key !== ' ') return;

    var tag = e.target && e.target.tagName ? e.target.tagName.toUpperCase() : '';
    if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT') return;

    if (state.mode === 'playing' || state.mode === 'countdown') {
      e.preventDefault();
    }
    if (state.mode === 'playing' && !e.repeat) {
      handleHit();
    }
  });

  window.addEventListener('resize', resizeCanvas);

  var toast = document.getElementById('hrScoreSavedToast');
  if (toast) {
    setTimeout(function () {
      toast.style.display = 'none';
    }, 4000);
  }

  resizeCanvas();
  renderHud(true);
  requestAnimationFrame(loop);
})();