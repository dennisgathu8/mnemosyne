# Mnemosyne 🧠

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Clojure](https://img.shields.io/badge/Clojure-1.11-blue.svg)](https://clojure.org/)
[![Status](https://img.shields.io/badge/Status-Experimental-red.svg)]()
![Zero Dynamic Resolution](https://img.shields.io/badge/Security-Zero_Dynamic_Resolution-green)

> **"Git for RAM."**
> A Distributed Operating System Kernel with Orthogonal Persistence.

Mnemosyne is an experimental micro-kernel architecture that challenges the traditional dichotomy between **Memory** and **Storage**. In Mnemosyne, there is no file system API. There is no manual serialization. All in-memory state is transparently, durably, and immutably persisted using a content-addressable Merkle DAG.

## 🏗 Architecture

Mnemosyne is composed of six autonomous agents, each governing a critical subsystem:

```mermaid
graph TD
    subgraph User Space
        REPL[Agent Epsilon: Interface Shell]
    end

    subgraph Kernel Space
        STM[Agent Beta: STM Engine]
        Raft[Agent Gamma: Consensus Core]
        Net[Agent Delta: Network Transport]
    end

    subgraph Storage Ring
        CAS[Agent Alpha: Persistence]
    end

    REPL --> STM
    STM --> Raft
    Raft --> Net
    STM --> CAS
    Raft --> CAS
```

## 🧩 The Agents

| Agent | Module | Responsibility |
|-------|--------|----------------|
| **Alpha** | `persistence` | **Content-Addressable Storage**. Implements a Merkle-DAG over memory-mapped files. Deduplicates data at the block level. |
| **Beta** | `stm` | **ACID Transactions**. Provides `m-dosync` and `MnemosyneRef`. Commits move the root hash of the world forward. |
| **Gamma** | `consensus` | **Raft Algorithm**. Handles leader election and log replication. Ensures strict linearizability across the cluster. |
| **Delta** | `transport` | **Network Layer**. Custom TCP protocol with built-in **Chaos Engineering** middleware for fault injection testing. |
| **Epsilon** | `interface` | **Visualizer & REPL**. Provides `fork`, `checkout`, `merge` commands for managing the OS state like a Git repo. |
| **Zeta** | `core` | **Supervisor**. Manages lifecycle, security audits (Zero Dynamic Resolution), and system boot. |

## 🚀 Getting Started

### Prerequisites

*   Java 17+
*   Clojure CLI

### Boot the Kernel

Run a single node in your terminal:

```bash
# Start Node 1 on port 9000
clojure -M -m mnemosyne.main --id node1 --port 9000
```

### Form a Cluster

Open a **second terminal** and launch a peer:

```bash
# Start Node 2 and join Node 1
clojure -M -m mnemosyne.main --id node2 --port 9001 --peers node1:9000
```

## 🎮 Interface Shell

Once inside the Mnemosyne shell, you have god-mode control over the system state.

```bash
# View current memory topology and branch pointers
mnemosyne:main> show

# Create a parallel universe (fork the OS state)
mnemosyne:main> fork feature/experiment-1

# Switch execution context to the new universe
mnemosyne:main> checkout feature/experiment-1
mnemosyne:feature/experiment-1> 
```

## 🛡 Security Guarantees

*   **Zero Dynamic Resolution**: The kernel is statically analyzed to ensure no usage of `eval` or runtime symbol resolution. code injection is mathematically impossible at the kernel level.
*   **Cryptographic Integrity**: All state pointers are SHA-256 hashes. Data corruption is detected instantly.

## 📄 License

MIT © Dennis Gathu
