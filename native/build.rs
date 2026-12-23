use std::fs;

fn main() {
    println!("cargo:rerun-if-changed=Cargo.lock");
    let lock = fs::read_to_string("Cargo.lock").expect("read the native Cargo.lock");
    let engine = lock
        .split("[[package]]")
        .find(|section| section.lines().any(|line| line == "name = \"typebit\""))
        .expect("find the TypeBit engine in Cargo.lock");
    let version = engine
        .lines()
        .find_map(|line| line.strip_prefix("version = \"")?.strip_suffix('"'))
        .expect("read the TypeBit engine version");
    println!("cargo:rustc-env=TYPEBIT_ENGINE_VERSION={version}");
}
