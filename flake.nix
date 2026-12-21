{
  inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixpkgs-unstable";

  outputs = { self, nixpkgs }:
    let
      systems = [ "x86_64-linux" "aarch64-linux" ];
    in
    {
      devShells = nixpkgs.lib.genAttrs systems (system:
        let
          pkgs = nixpkgs.legacyPackages.${system};

          glfwLibs = with pkgs; [
            libglvnd
            mesa
            libX11
            libXext
            libXrandr
            libXi
            libXcursor
            libXinerama
            libXxf86vm
            alsa-lib
          ];
        in
        {
          default = pkgs.mkShell {
            packages = [ pkgs.jdk21 ] ++ glfwLibs;

            env.LIBGL_DRIVERS_PATH = "${pkgs.mesa}/lib/dri";

            shellHook = ''
              export LD_LIBRARY_PATH="${pkgs.lib.makeLibraryPath glfwLibs}''${LD_LIBRARY_PATH:+:$LD_LIBRARY_PATH}"
            '';
          };
        });
    };
}
