(function(){
'use strict';
var root=document.getElementById('nhBrain');
if(!root||!window.fetch)return;
var SB_URL='https://qrgbwqujgbkknhhvohvs.supabase.co';
var SB_KEY='sb_publishable_L1CxKyGYEFZe7Fri5TTSSQ_A4sTUNki';
var content=root.querySelector('#nhBrainContent');
var games=[
 ['sequence','🔢','Number Sequence'],['memory','🃏','Memory Match'],['sudoku','🔢','Sudoku'],
 ['pattern','🔷','Pattern Master'],['logic','🧩','Logical Reasoning'],['math','⚡','Math Speed'],
 ['reaction','🎯','Brain Reaction'],['chess','♟️','Chess Puzzle'],['words','🔤','Word Search'],
 ['spatial','🧊','Spatial Intelligence']
];
var activeGame='',sessionId='',challenge=null,level=1,waitTimer=null,selected=[],foundPaths=[],foundWords=[],matched=[],opened=[],cards=[],moves=0;
function token(){return localStorage.getItem('nh_access')||'';}
function esc(v){return String(v).replace(/[&<>"']/g,function(c){return {'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c];});}
function stop(){if(waitTimer){clearTimeout(waitTimer);waitTimer=null;}}
function feedback(msg,bad){var el=root.querySelector('#nhFeedback');if(el){el.textContent=msg;el.style.color=bad?'#ff9aa5':'#8ff0d7';}}
function authHeaders(){var t=token();if(!t)throw new Error('Sign in to save Brain Arena scores.');return {apikey:SB_KEY,Authorization:'Bearer '+t,'Content-Type':'application/json'};}
async function api(body){
 var res=await fetch(SB_URL+'/functions/v1/brain-arena-score',{method:'POST',headers:authHeaders(),body:JSON.stringify(body)});
 var data=await res.json().catch(function(){return {};});
 if(!res.ok)throw new Error(data.error||'Secure scoring service is not available yet.');
 return data;
}
function frame(title,desc,body){
 content.innerHTML='<div class="nh-row"><button class="nh-back" id="nhSecureBack">← All games</button><span class="nh-muted">SERVER-VERIFIED SCORE</span></div><section class="nh-panel"><h2>'+esc(title)+'</h2><div class="nh-muted">'+esc(desc||'')+'</div>'+body+'<div class="nh-feedback" id="nhFeedback" aria-live="polite"></div><div class="nh-row"><button class="nh-option" id="nhSecureLeaderboard">🏆 View Top 100 Ranking</button></div></section>';
 root.querySelector('#nhSecureBack').onclick=home;
 root.querySelector('#nhSecureLeaderboard').onclick=leaderboard;
}
function gameName(id){var g=games.find(function(x){return x[0]===id;});return g?g[2]:id;}
function levelFor(id){try{var all=JSON.parse(localStorage.getItem('nh_brain_levels')||'{}');return Math.max(1,Math.min(10,Number(all[id]&&all[id].level)||1));}catch(e){return 1;}}
function saveBest(score){try{var b=JSON.parse(localStorage.getItem('nh_brain_best')||'{}');b[activeGame]=Math.max(Number(b[activeGame]||0),Number(score)||0);localStorage.setItem('nh_brain_best',JSON.stringify(b));localStorage.setItem('nh_brain_played',String(Number(localStorage.getItem('nh_brain_played')||0)+1));}catch(e){}}
function home(){
 stop();activeGame='';sessionId='';challenge=null;
 var best={};try{best=JSON.parse(localStorage.getItem('nh_brain_best')||'{}');}catch(e){}
 var total=Number(localStorage.getItem('nh_brain_played')||0);
 content.innerHTML='<section class="nh-hero"><h1>Your mind. Your next level. 🚀</h1><p>Ten brain challenges. Every leaderboard point is checked by the Namhohind server.</p></section><div class="nh-stats"><div class="nh-stat"><b>'+total+'</b><small>Games played</small></div><div class="nh-stat"><b>'+Object.keys(best).length+'/10</b><small>Games tried</small></div><div class="nh-stat"><b>✓</b><small>Server-verified scores</small></div></div><div class="nh-row"><b>Choose your challenge</b><span class="nh-muted">Your best scores stay on this device</span></div><div class="nh-grid">'+games.map(function(g){return '<button class="nh-game" data-secure-game="'+g[0]+'"><span class="nh-best">BEST '+Number(best[g[0]]||0)+'</span><span class="ico">'+g[1]+'</span><b>'+g[2]+'</b><small>Server-verified challenge</small></button>';}).join('')+'</div>';
 content.querySelectorAll('[data-secure-game]').forEach(function(b){b.onclick=function(){start(b.getAttribute('data-secure-game'));};});
}
async function start(id){
 stop();activeGame=id;level=levelFor(id);sessionId='';challenge=null;selected=[];foundPaths=[];foundWords=[];matched=[];opened=[];moves=0;
 frame(gameName(id),'Preparing a fresh server-issued challenge…','<p class="nh-muted">Please wait.</p>');
 try{
  var data=await api({action:'issue',game_id:id,level:level});
  sessionId=data.session_id;challenge=data.challenge;
  if(!sessionId||!challenge)throw new Error('The server returned an incomplete challenge.');
  renderChallenge();
 }catch(e){frame(gameName(id),'Secure challenge unavailable.','<p class="nh-muted">'+esc(e.message)+'</p><button class="nh-primary" id="nhRetry">Try again</button>');root.querySelector('#nhRetry').onclick=function(){start(id);};}
}
function optionButtons(options,attr){return '<div class="nh-options">'+options.map(function(v){return '<button class="nh-option" '+attr+'="'+esc(v)+'">'+esc(v)+'</button>';}).join('')+'</div>';}
function renderChallenge(){
 if(activeGame==='sequence'||activeGame==='pattern'){
  frame(gameName(activeGame),'Complete the pattern.','<div class="nh-seq">'+challenge.values.map(function(v){return v===null?'?':v;}).join('　')+'</div>'+optionButtons(challenge.options,'data-answer'));
  root.querySelectorAll('[data-answer]').forEach(function(b){b.onclick=function(){submit({value:Number(b.getAttribute('data-answer'))});};});return;
 }
 if(activeGame==='logic'){
  frame(gameName(activeGame),challenge.prompt,optionButtons(challenge.options,'data-answer'));
  root.querySelectorAll('[data-answer]').forEach(function(b){b.onclick=function(){var v=b.getAttribute('data-answer');submit({value:/^-?\d+(\.\d+)?$/.test(v)?Number(v):v});};});return;
 }
 if(activeGame==='math'){
  frame(gameName(activeGame),challenge.prompt,'<input class="nh-answer" id="nhSecureAnswer" type="number" inputmode="numeric" placeholder="Your answer"><button class="nh-primary" id="nhSecureSubmit">Submit answer</button>');
  root.querySelector('#nhSecureSubmit').onclick=function(){var v=root.querySelector('#nhSecureAnswer').value;if(v==='')return;submit({value:Number(v)});};return;
 }
 if(activeGame==='spatial'){
  frame(gameName(activeGame),challenge.prompt,'<div class="nh-seq">'+esc(challenge.symbol)+'</div>'+optionButtons(challenge.options,'data-answer'));
  root.querySelectorAll('[data-answer]').forEach(function(b){b.onclick=function(){submit({value:b.getAttribute('data-answer')});};});return;
 }
 if(activeGame==='memory'){renderMemory();return;}
 if(activeGame==='sudoku'){renderSudoku();return;}
 if(activeGame==='reaction'){renderReaction();return;}
 if(activeGame==='chess'){renderChess();return;}
 if(activeGame==='words'){renderWords();return;}
}
async function submit(answer){
 var buttons=root.querySelectorAll('button');buttons.forEach(function(b){b.disabled=true;});
 feedback('Checking your answer securely…');
 try{
  var result=await api({action:'submit',session_id:sessionId,answer:answer});
  if(!result.accepted)throw new Error('Answer was not accepted.');
  saveBest(result.score||1);
  frame(gameName(activeGame),'Verified by Namhohind server.','<div class="nh-hero" style="margin-top:16px"><h1>✓ Correct!</h1><p>Your answer has been verified. New total: '+Number(result.score||0)+' points.</p></div><button class="nh-primary" id="nhNext" style="margin-top:16px">Next challenge</button><button class="nh-option" id="nhHome" style="margin:12px">All games</button>');
  root.querySelector('#nhNext').onclick=function(){start(activeGame);};
  root.querySelector('#nhHome').onclick=home;
 }catch(e){frame(gameName(activeGame),'Answer not accepted.','<p class="nh-muted">'+esc(e.message)+'</p><button class="nh-primary" id="nhRetryGame">Get a new challenge</button>');root.querySelector('#nhRetryGame').onclick=function(){start(activeGame);};}
}
function renderMemory(){
 cards=challenge.cards.slice();
 function draw(){
  frame('Memory Match','Find all '+challenge.pairCount+' matching pairs. Moves: '+moves+' · Matched: '+matched.length+'/'+challenge.pairCount,
   '<div class="nh-memory">'+cards.map(function(v,i){var shown=matched.indexOf(i)>=0||opened.indexOf(i)>=0;return '<button class="nh-tile '+(matched.indexOf(i)>=0?'done':'')+'" data-card="'+i+'">'+(shown?esc(v):'?')+'</button>';}).join('')+'</div>');
  root.querySelectorAll('[data-card]').forEach(function(b){b.onclick=function(){
   var i=Number(b.getAttribute('data-card'));if(opened.length===2||matched.indexOf(i)>=0||opened.indexOf(i)>=0)return;
   opened.push(i);draw();
   if(opened.length===2){moves++;var a=opened[0],z=opened[1];if(cards[a]===cards[z]){matched.push(a,z);opened=[];if(matched.length===cards.length){var pairs=[];for(var j=0;j<cards.length;j++){if(matched.indexOf(j)>=0){var other=cards.findIndex(function(x,k){return k>j&&cards[k]===cards[j]&&matched.indexOf(k)>=0;});if(other>j)pairs.push([j,other]);}}pairs=pairs.map(function(p){return p.sort(function(x,y){return x-y;});}).sort(function(x,y){return x[0]-y[0];});submit({pairs:pairs});}else draw();}else{setTimeout(function(){opened=[];draw();},650);}}
  };});
 }
 draw();
}
function renderSudoku(){
 var p=challenge.puzzle;
 frame('Sudoku','Complete the grid. The server checks the entire 81-cell solution.','<div class="nh-sudoku">'+p.map(function(v,i){return '<input data-cell="'+i+'" inputmode="numeric" maxlength="1" '+(v?'value="'+v+'" readonly':'placeholder="·"')+'>';}).join('')+'</div><button class="nh-primary" id="nhSudokuSubmit">Verify completed grid</button>');
 root.querySelector('#nhSudokuSubmit').onclick=function(){var grid=Array.from(root.querySelectorAll('[data-cell]')).map(function(e){return Number(e.value)||0;});if(grid.some(function(v){return v<1||v>9;})){feedback('Fill every cell with a number from 1 to 9.',true);return;}submit({grid:grid});};
}
function renderReaction(){
 var wait=Number(challenge.waitMs)||1500;
 frame('Brain Reaction','Press start, wait for green, then tap once. The server checks elapsed time.','<div id="nhReact" style="border-radius:20px;background:#b84a68;text-align:center;padding:55px 10px;font-size:24px;font-weight:1000;margin:18px 0">WAIT…</div><button class="nh-primary" id="nhReactStart">Start test</button>');
 var box=root.querySelector('#nhReact'),go=root.querySelector('#nhReactStart'),ready=false;
 go.onclick=function(){go.disabled=true;box.textContent='WAIT…';box.style.background='#b84a68';waitTimer=setTimeout(function(){ready=true;box.textContent='TAP NOW!';box.style.background='#138a67';},wait);};
 box.onclick=function(){if(!ready){feedback('Wait until the signal turns green.',true);return;}box.onclick=null;submit({tapped:true});};
}
function renderChess(){
 var safe=challenge.safeSquares||[];
 var board=Array(64).fill('');board[0]='♚';board[4]='♜';board[60]='♔';
 frame('Chess Puzzle','Move the white king to a safe square.','<div class="nh-chess">'+board.map(function(piece,i){var light=((Math.floor(i/8)+i%8)%2===0);return '<button class="'+(light?'light':'dark')+'" data-square="'+i+'">'+piece+'</button>';}).join('')+'</div><div class="nh-options">'+safe.map(function(i){return '<button class="nh-option" data-dest="'+i+'">Safe square '+i+'</button>';}).join('')+'</div>');
 root.querySelectorAll('[data-dest]').forEach(function(b){b.onclick=function(){submit({destination:Number(b.getAttribute('data-dest'))});};});
 root.querySelectorAll('[data-square]').forEach(function(b){var i=Number(b.getAttribute('data-square'));if(safe.indexOf(i)>=0)b.classList.add('safe');});
}
function renderWords(){
 var grid=challenge.grid,words=challenge.words,size=grid.length;
 function draw(){
  frame('Word Search','Select each word in a straight line. Found '+foundWords.length+'/'+words.length+'.','<div class="nh-row">'+words.map(function(w){return '<b style="color:'+(foundWords.indexOf(w)>=0?'#77e7c8':'white')+'">'+(foundWords.indexOf(w)>=0?'✓ ':'')+esc(w)+'</b>';}).join(' · ')+'</div><div class="nh-words">'+grid.flat().map(function(x,i){return '<button class="nh-letter '+(selected.indexOf(i)>=0?'sel':'')+'" data-word-cell="'+i+'">'+esc(x)+'</button>';}).join('')+'</div>');
  root.querySelectorAll('[data-word-cell]').forEach(function(b){b.onclick=function(){select(Number(b.getAttribute('data-word-cell')));};});
 }
 function reset(){selected=[];draw();}
 function select(index){
  if(selected.indexOf(index)>=0)return;
  if(selected.length){var prev=selected[selected.length-1],pr=Math.floor(prev/size),pc=prev%size,cr=Math.floor(index/size),cc=index%size,dr=cr-pr,dc=cc-pc;
   if(Math.abs(dr)>1||Math.abs(dc)>1||(!dr&&!dc)){selected=[index];draw();return;}
   if(selected.length===1)selected.dir=[dr,dc];
   else if(!selected.dir||dr!==selected.dir[0]||dc!==selected.dir[1]){selected=[index];draw();return;}
  }
  selected.push(index);
  var str=selected.map(function(n){return grid[Math.floor(n/size)][n%size];}).join('');
  var rev=str.split('').reverse().join('');
  var word=words.find(function(w){return foundWords.indexOf(w)<0&&(w===str||w===rev);});
  if(word){
   var cells= str===word?selected.slice():selected.slice().reverse();
   foundWords.push(word);foundPaths.push({word:word,cells:cells});
   selected=[];
   if(foundWords.length===words.length){foundPaths.sort(function(a,b){return a.word.localeCompare(b.word);});submit({paths:foundPaths});}
   else draw();
   return;
  }
  if(!words.some(function(w){return foundWords.indexOf(w)<0&&(w.indexOf(str)===0||w.split('').reverse().join('').indexOf(str)===0);}))reset();
  else draw();
 }
 draw();
}
async function leaderboard(){
 try{
  var res=await fetch(SB_URL+'/rest/v1/rpc/get_brain_arena_leaderboard',{method:'POST',headers:authHeaders(),body:JSON.stringify({p_game_id:activeGame})});
  var rows=await res.json();if(!res.ok)throw new Error(rows.message||'Could not load ranking.');
  var html='<div class="nh-panel"><h2>Top 100 · '+esc(gameName(activeGame))+'</h2>';
  html+=rows.length?rows.map(function(x){return '<div class="nh-row" style="padding:9px;border-bottom:1px solid #ffffff20"><b>#'+Number(x.rank)+' · '+esc(x.player_name)+(x.is_me?' (You)':'')+'</b><strong>'+Number(x.score)+' pts</strong></div>';}).join(''):'<p class="nh-muted">No scores yet.</p>';
  html+='<button class="nh-option" id="nhLeaderboardBack">Back</button></div>';
  var existing=root.querySelector('#nhSecureRanking');if(existing)existing.remove();
  var wrap=document.createElement('div');wrap.id='nhSecureRanking';wrap.innerHTML=html;content.appendChild(wrap);wrap.querySelector('#nhLeaderboardBack').onclick=function(){wrap.remove();};
 }catch(e){feedback(e.message,true);}
}
function open(){root.style.display='block';home();}
function close(){stop();root.style.display='none';}
window.openBrainArena=open;
window.closeBrainArena=close;
var closeBtn=root.querySelector('#nhBrainClose');if(closeBtn)closeBtn.onclick=close;
if(location.hash==='#brain-arena')open();
})();
