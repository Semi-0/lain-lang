{ pkgs, stage, version, jdk }:
let
  source = builtins.path {
    path = stage + "/source";
    name = "lain-checkouts";
    filter = path: type: type != "directory" || baseNameOf path != ".cpcache";
  };
  deps = builtins.path { path = stage + "/home"; name = "lain-dependencies"; };
  cli = builtins.path { path = stage + "/cli"; name = "clojure-cli"; };
  java = builtins.path { path = jdk; name = "build-jdk"; };
  jre = builtins.path { path = stage + "/jre"; name = "temurin-17"; };
  companion = builtins.path {
    path = stage + "/assets/${version}/lain-ttms-${version}.tar.gz";
    name = "lain-ttms.tar.gz";
  };
  check = pkgs.writeShellScript "rebuild-lain" ''
    set -euo pipefail
    test ! -e ~/.m2 && test ! -e ~/.gitlibs
    cp -R ${source}/. ${deps}/. "$HOME/"
    cp -R ${jre} "$HOME/jre"
    chmod -R u+w "$HOME"
    export JAVA_HOME=${java} LAIN_CLI=${cli}
    export PATH="$JAVA_HOME/bin:$LAIN_CLI:$PATH"
    export JAVA_TOOL_OPTIONS="-XX:ActiveProcessorCount=2 -XX:TieredStopAtLevel=1 -Xmx2100m"
    export GIT_ALLOW_PROTOCOL=file
    version=${pkgs.lib.escapeShellArg version}

    cd "$HOME/runtime"
    git rev-parse HEAD
    release/build.sh "$version" "$HOME/jre"
    (cd "target/release/$version"; sha256sum -c ./*.sha256)

    cd "$HOME/public"
    git rev-parse HEAD
    scripts/build-ttms-preview "$version"
    cmp "dist/lain-ttms-$version.tar.gz" ${companion}
  '';
in pkgs.testers.runNixOSTest {
  name = "lain-rebuild";
  requiredFeatures.kvm = false;
  nodes.machine = { pkgs, ... }: {
    virtualisation.cores = 2;
    virtualisation.memorySize = 4096;
    virtualisation.diskSize = 4096;
    programs.nix-ld.enable = true;
    environment.systemPackages = with pkgs; [ bash gitMinimal gnutar gzip coreutils diffutils ];
    users.users.reader = { isNormalUser = true; shell = pkgs.bashInteractive; };
  };
  testScript = ''
    machine.wait_for_unit("multi-user.target")
    print(machine.succeed("su - reader -c '${check}'"))
  '';
}
