# MP3 export encoder

AVault uses `io.github.raphimc:jump3r:1.0.6`, the Java port of the LAME MP3 encoder,
under LGPL 2.1 or later. Copyright notices and licenses in the upstream sources
remain applicable. AVault uses the unmodified codec core with its own Android
PCM adapter; it does not use the Java Sound frontend.

- Source: <https://codeberg.org/RaphiMC/jump3r>
- Exact source artifact: <https://repo.maven.apache.org/maven2/io/github/raphimc/jump3r/1.0.6/jump3r-1.0.6-sources.jar>
- License: [LGPL 2.1 text packaged in the app](app/src/main/assets/licenses/jump3r-LGPL-2.1.txt)
- LAME project: <https://lame.sourceforge.io/>

The Maven Central binary was checked against its published SHA-1 checksum
`cb5986bfe2ef1cab0ac64bb407b29106bbae2950`. Its SHA-256 is
`f9d7a7d7913ebaaff155b2d86938e6b91796128bb532bccb13f719df24883f51`.

AVault source and its Gradle dependency coordinates are provided so a modified
compatible encoder can be substituted when rebuilding the application. This
notice supplements the existing repository and component license notices.
