{ pkgs ? import <nixpkgs> {} }:

with pkgs;

(buildFHSUserEnv {
  name = "opensearch-pagination-extension";
  targetPkgs = pkgs: [
    (bashInteractive.override { forFHSEnv = true; })
  ];
  runScript = pkgs.writeScript "init.sh" ''
    export JAVA_HOME="${pkgs.jdk11}/lib/openjdk"
    exec bash
  '';
}).env
