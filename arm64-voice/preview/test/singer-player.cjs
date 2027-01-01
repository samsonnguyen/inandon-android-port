// Local regression player. Reverse ports 1100 and 8765, then pair with 7f000001.
// Select Amber, go back, select Blue. Only the spinner should appear before
// Blue's results, even if Amber's page is still in flight. Grey has no songs.
const { WebSocketServer, WebSocket } = require("ws");
const singers = ["Amber", "Blue", "Grey"];
for (const port of [8765, 1100]) {
  const server = new WebSocketServer({host: "127.0.0.1", port});
  server.on("connection", ws => {
    ws.on("error", () => {});
    ws.on("message", data => {
      const [, verb, filter = ""] = data.toString().split(":");
      const singer = filter.split("|")[6];
      const count = singer === "Grey" ? 0 : 3;
      const send = (reply, delay = 0) => setTimeout(() => {
        if (ws.readyState === WebSocket.OPEN) ws.send("server:" + reply);
      }, delay);
      console.log(Date.now(), verb, filter);
      switch (verb) {
        case "setting_info": case "sync_data":
          send("setting_info:1:1:0:7F000001:0:0:0");
          break;
        case "singer_count": send("singer_count:3"); break;
        case "singer_query":
          send("singer_query:3:" + singers.map((name, i) => `90${1000+i}|${name}|1||1|0`).join(":"));
          break;
        case "song_count": send("song_count:" + count, 600); break;
        case "song_query":
          send("song_query:" + count + Array.from({length: count}, (_, i) =>
            `:0000850${i}|${singer} Song ${i+1}|${singer}|1|1|0|0|0|0`).join(""), 2400);
          break;
      }
    });
  });
}
