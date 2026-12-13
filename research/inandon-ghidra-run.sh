#!/bin/bash
set -eu
workspace="$PWD"
stage=$(mktemp -d /tmp/inandon-ghidra.XXXXXX)
tar -xf "$workspace/rea-linux-tools/jdk.tar.gz" -C "$stage"
tar -xf "$workspace/rea-linux-tools/node.tar.gz" -C "$stage"
cp -r "$workspace/rea-linux-tools/ghidra_12.2_PUBLIC" "$stage/"
export JAVA_HOME=$(echo "$stage"/jdk-*)
export GHIDRA_INSTALL_DIR="$stage/ghidra_12.2_PUBLIC"
export PATH="$JAVA_HOME/bin:$stage/node-v24.22.1-linux-x64/bin:$PATH"
chmod +x "$GHIDRA_INSTALL_DIR"/support/{analyzeHeadless,launch.sh}
find "$GHIDRA_INSTALL_DIR/Ghidra" -path '*/os/linux_x86_64/*' -type f -exec chmod +x {} +
cli=$(find "$workspace/rea-npm-cache/_npx" -path '*/rea-agents/package.json' -print -quit)
cli=$(node -e 'const p=process.argv[1];const j=require(p);console.log(require("path").join(require("path").dirname(p),j.bin.rea))' "$cli")
mkdir -p "$workspace/inandon-ghidra"
for file in "$workspace"/inandon-re/resources/lib/armeabi/*.so; do
  name=$(basename "$file")
  cp "$file" "$stage/"
  (
    node "$cli" analyze "$stage/$name" --provider ghidra --json >"$workspace/inandon-ghidra/$name.overview.json"
    node "$cli" decompile "$stage/$name" JNI_OnLoad --provider ghidra --json >"$workspace/inandon-ghidra/$name.jni.json"
  ) &
done
wait
