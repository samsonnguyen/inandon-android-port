// Run with node and the ws package. Deliberately advertises no vendor voice support.
const {WebSocketServer} = require("ws");
for (const port of [8765, 1100]) {
  const server = new WebSocketServer({host: "127.0.0.1", port});
  server.on("listening", () => console.log("Listening", port));
  server.on("connection", ws => {
    ws.on("error", () => {});
    ws.on("message", data => {
      const [,verb,...args] = data.toString().split(":");
      const send = msg => ws.send("server:" + msg);
      switch (verb) {
        case "setting_info": case "sync_data":
          send("setting_info:1:1:0:7F000001:0:0:0");
          console.log("Connected without speech bit", port);
          break;
        case "singer_query":
          console.log(verb, args[0].split("|")[3]);
          send("singer_query:1:901897|Jay Chou|1||1|0");
          break;
        case "song_query":
          console.log(verb, args[0].split("|").slice(5,7));
          send("song_query:1:00008507|Sunny Day|Jay Chou|1|1|0|0|0|0");
          break;
        case "select_add": console.log(verb, ...args); break;
        case "voice": console.error("Unexpected vendor command"); break;
        case "next": case "replay": case "mute": case "pause":
        case "yc_bc": case "vol_up": case "vol_dn": console.log(verb); break;
      }
    });
  });
  setTimeout(() => { for (const ws of server.clients) ws.terminate(); server.close(); }, 3600000);
}
