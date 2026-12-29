import "jsr:@supabase/functions-js/edge-runtime.d.ts";

const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, apikey, content-type",
  "Access-Control-Allow-Methods": "POST, OPTIONS",
  "Content-Type": "application/json",
};

const games = ["sequence", "memory", "sudoku", "pattern", "logic", "math", "reaction", "chess", "words", "spatial"];
const icons = ["🍀","🚀","🎧","🌈","🦊","⚽","🍉","⭐","🎲","🧿","🎯","🪐","🐙","🍇","🎸","🦋"];
const symbols = ["↗","↘","↙","↖","↑","↓","←","→","◢","◣","◤","◥","└","┌","┐","┘"];
const dictionary = ["BRAIN","MEMORY","LOGIC","FOCUS","PUZZLE","REASON","ATTENTION","PATTERN","NUMBER","SOLVE","THINK","VISION","RIDDLE","MATRIX","INSIGHT","MENTAL"];

function rand(min: number, max: number): number {
  const a = new Uint32Array(1);
  crypto.getRandomValues(a);
  return min + (a[0] % (max - min + 1));
}
function shuffle<T>(items: T[]): T[] {
  const out = [...items];
  for (let i = out.length - 1; i > 0; i--) {
    const j = rand(0, i);
    [out[i], out[j]] = [out[j], out[i]];
  }
  return out;
}
function makeChallenge(game: string, level: number) {
  const lv = Math.max(1, Math.min(10, Math.floor(level || 1)));
  if (game === "sequence" || game === "pattern") {
    const start = rand(2, 30 + lv * 5), step = rand(1, 3 + lv * 2);
    const values = [0,1,2,3].map(i => start + step * i);
    const answer = start + step * 4;
    const options = shuffle([answer, answer + rand(1, lv + 4), Math.max(0, answer - rand(1, lv + 4)), answer + rand(5, lv + 9)]);
    return { challenge: { values: [...values, null], options }, answer: { value: answer }, points: 1, minDuration: 0 };
  }
  if (game === "logic") {
    const x = rand(2, 8 + lv * 2), y = rand(2, 8 + lv * 2);
    const answer = x * y * 2;
    return { challenge: { prompt: `If ${x} boxes each contain ${y} pairs of gloves, how many individual gloves are there?`, options: shuffle([answer, answer / 2, answer + x, answer + y]) }, answer: { value: answer }, points: 1, minDuration: 0 };
  }
  if (game === "math") {
    const a = rand(2, 20 + lv * 4), b = rand(2, 12 + lv * 2), answer = a + b;
    return { challenge: { prompt: `${a} + ${b} = ?` }, answer: { value: answer }, points: 1, minDuration: 0 };
  }
  if (game === "spatial") {
    const correct = symbols[rand(0, symbols.length - 1)];
    const options = shuffle([correct, ...shuffle(symbols.filter(x => x !== correct)).slice(0, 3)]);
    return { challenge: { prompt: "Choose the exact orientation shown.", symbol: correct, options }, answer: { value: correct }, points: 1, minDuration: 0 };
  }
  if (game === "memory") {
    const pairCount = Math.min(8, 3 + Math.floor(lv / 2));
    const faces = shuffle(icons).slice(0, pairCount);
    const deck = shuffle([...faces, ...faces]);
    const pairs: number[][] = [];
    const used = new Set<number>();
    for (let i = 0; i < deck.length; i++) {
      if (used.has(i)) continue;
      const j = deck.findIndex((v, n) => n > i && !used.has(n) && v === deck[i]);
      if (j >= 0) { pairs.push([i, j]); used.add(i); used.add(j); }
    }
    return { challenge: { cards: deck, pairCount }, answer: { pairs: shuffle(pairs).map(p => p.sort((a,b)=>a-b)).sort((a,b)=>a[0]-b[0]) }, points: 1, minDuration: 0 };
  }
  if (game === "sudoku") {
    const base = [
      5,3,0,0,7,0,0,0,0, 6,0,0,1,9,5,0,0,0, 0,9,8,0,0,0,0,6,0,
      8,0,0,0,6,0,0,0,3, 4,0,0,8,0,3,0,0,1, 7,0,0,0,2,0,0,0,6,
      0,6,0,0,0,0,2,8,0, 0,0,0,4,1,9,0,0,5, 0,0,0,0,8,0,0,7,9
    ];
    const solution = [
      5,3,4,6,7,8,9,1,2, 6,7,2,1,9,5,3,4,8, 1,9,8,3,4,2,5,6,7,
      8,5,9,7,6,1,4,2,3, 4,2,6,8,5,3,7,9,1, 7,1,3,9,2,4,8,5,6,
      9,6,1,5,3,7,2,8,4, 2,8,7,4,1,9,6,3,5, 3,4,5,2,8,6,1,7,9
    ];
    const map = shuffle([1,2,3,4,5,6,7,8,9]);
    const mappedSolution = solution.map(v => map[v - 1]);
    const mappedPuzzle = base.map(v => v ? map[v - 1] : 0);
    const blanks = Math.min(52, 30 + (lv - 1) * 2);
    const filled = mappedPuzzle.map((v,i)=>v?i:-1).filter(i=>i>=0);
    shuffle(filled).slice(0, blanks - 30).forEach(i => mappedPuzzle[i] = 0);
    return { challenge: { puzzle: mappedPuzzle }, answer: { grid: mappedSolution }, points: 5, minDuration: 0 };
  }
  if (game === "reaction") {
    const waitMs = rand(1100, 2800);
    return { challenge: { waitMs, instruction: "Wait for the signal, then tap once." }, answer: { tapped: true }, points: 1, minDuration: waitMs };
  }
  if (game === "chess") {
    const safeSquares = [51,53,59,61];
    return { challenge: { board: { blackKing: 0, blackRook: 4, whiteKing: 60 }, safeSquares }, answer: { destination: safeSquares[rand(0, safeSquares.length - 1)] }, points: 1, minDuration: 0 };
  }
  if (game === "words") {
    const size = 10;
    const targets = shuffle(dictionary).slice(0, 4);
    const grid = Array.from({length:size},()=>Array(size).fill(""));
    const placements: Array<{word:string;cells:number[]}> = [];
    const dirs = [[-1,-1],[-1,0],[-1,1],[0,-1],[0,1],[1,-1],[1,0],[1,1]];
    for (const word of [...targets].sort((a,b)=>b.length-a.length)) {
      const candidates: number[][] = [];
      for (const [dr,dc] of dirs) for (let r=0;r<size;r++) for (let c=0;c<size;c++) {
        const er=r+dr*(word.length-1), ec=c+dc*(word.length-1);
        if(er<0||er>=size||ec<0||ec>=size) continue;
        const cells=Array.from({length:word.length},(_,k)=>(r+dr*k)*size+c+dc*k);
        if(cells.every(n=>!grid[Math.floor(n/size)][n%size])) candidates.push(cells);
      }
      const cells=candidates[rand(0,candidates.length-1)];
      cells.forEach((n,k)=>grid[Math.floor(n/size)][n%size]=word[k]);
      placements.push({word,cells});
    }
    const alphabet="ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    for(let r=0;r<size;r++) for(let c=0;c<size;c++) if(!grid[r][c]) grid[r][c]=alphabet[rand(0,25)];
    return { challenge: { grid, words: targets }, answer: { paths: placements.map(p=>({word:p.word,cells:p.cells})).sort((a,b)=>a.word.localeCompare(b.word)) }, points: 1, minDuration: 0 };
  }
  throw new Error("Unsupported game");
}

async function rpc(url: string, key: string, name: string, body: unknown) {
  const response = await fetch(`${url}/rest/v1/rpc/${name}`, {
    method: "POST",
    headers: { apikey: key, Authorization: `Bearer ${key}`, "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  const data = await response.json().catch(() => null);
  if (!response.ok) throw new Error(typeof data?.message === "string" ? data.message : "Database request failed");
  return data;
}

Deno.serve(async (req: Request) => {
  if (req.method === "OPTIONS") return new Response("ok", { headers: cors });
  if (req.method !== "POST") return Response.json({ error: "Method not allowed" }, { status: 405, headers: cors });

  try {
    const url = Deno.env.get("SUPABASE_URL");
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
    if (!url || !serviceKey) throw new Error("Server configuration unavailable");

    const authorization = req.headers.get("Authorization") || "";
    const bearer = authorization.match(/^Bearer\s+(.+)$/i)?.[1];
    const clientKey = req.headers.get("apikey");
    if (!bearer || !clientKey) return Response.json({ error: "Sign in required" }, { status: 401, headers: cors });

    const authResponse = await fetch(`${url}/auth/v1/user`, { headers: { apikey: clientKey, Authorization: `Bearer ${bearer}` } });
    if (!authResponse.ok) return Response.json({ error: "Invalid or expired session" }, { status: 401, headers: cors });
    const user = await authResponse.json();
    if (!user?.id) return Response.json({ error: "Sign in required" }, { status: 401, headers: cors });

    const body = await req.json();
    if (body.action === "issue") {
      const game = String(body.game_id || "");
      if (!games.includes(game)) return Response.json({ error: "Invalid game" }, { status: 400, headers: cors });
      const level = Number.isFinite(Number(body.level)) ? Number(body.level) : 1;
      const generated = makeChallenge(game, level);
      const sessionId = await rpc(url, serviceKey, "brain_arena_issue_challenge", {
        p_user_id: user.id,
        p_game_id: game,
        p_challenge: generated.challenge,
        p_expected_answer: generated.answer,
        p_points: generated.points,
        p_min_duration_ms: generated.minDuration,
      });
      return Response.json({ session_id: sessionId, game_id: game, challenge: generated.challenge }, { headers: cors });
    }
    if (body.action === "submit") {
      if (typeof body.session_id !== "string" || !body.answer || typeof body.answer !== "object") {
        return Response.json({ error: "Invalid submission" }, { status: 400, headers: cors });
      }
      const score = await rpc(url, serviceKey, "brain_arena_complete_challenge", {
        p_session_id: body.session_id,
        p_user_id: user.id,
        p_answer: body.answer,
      });
      return Response.json({ accepted: true, score }, { headers: cors });
    }
    return Response.json({ error: "Unknown action" }, { status: 400, headers: cors });
  } catch (error) {
    const message = error instanceof Error ? error.message : "Request failed";
    return Response.json({ error: message }, { status: 400, headers: cors });
  }
});
