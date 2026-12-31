{ pkgs, stage, version }:
let
  assets = builtins.path { path = stage + "/assets"; name = "lain-release-assets"; };
  tests = builtins.path { path = stage + "/suites"; name = "lain-test-fixtures"; };
  suite = pkgs.writeShellScript "lain-installed-suite" ''
    exec bash ${./check-installed} ${assets} ${tests} ${pkgs.lib.escapeShellArg version}
  '';
in pkgs.testers.runNixOSTest {
  name = "lain-installed-suite";
  nodes.machine = { pkgs, ... }: {
    virtualisation.cores = 2;
    virtualisation.memorySize = 5120;
    programs.nix-ld.enable = true;
    environment.systemPackages = with pkgs; [ bash curl gnutar gzip coreutils util-linux ];
    users.users.reader = { isNormalUser = true; shell = pkgs.bashInteractive; };
  };
  testScript = ''
    machine.wait_for_unit("multi-user.target")
    machine.succeed("su - reader -c 'test -z \"$(command -v java)\"'")
    print(machine.succeed("su - reader -c '${suite}'"))
  '';
}
