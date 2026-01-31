# Mnemosyne: Distributed Orthogonal Persistence OS

Mnemosyne is a prototype operating system kernel written in Clojure, exploring the concept of **Orthogonal Persistence**. In this system, there is no distinction between memory and storage; all state changes are automatically and transactionally durable.

## 🏗 Architecture

The system was constructed by a swarm of specialized autonomous agents:

*   **Agent Alpha (Persistence)**: Implements a Content-Addressable Storage (CAS) engine using Merkle DAGs over memory-mapped files.
*   **Agent Beta (STM)**: Provides ACID Software Transactional Memory (`m-dosync`, `MnemosyneRef`) that transparently persists modifications to the CAS.
*   **Agent Gamma (Consensus)**: Implements the Raft consensus algorithm for distributed log replication and leader election.
*   **Agent Delta (Network)**: A custom TCP transport layer with built-in Chaos Engineering middleware for failure simulation.
*   **Agent Epsilon (Interface)**: An interactive "Interface Shell" providing Git-like semantics for RAM (`fork`, `checkout`, `merge`) and a real-time topology visualizer.
*   **Agent Zeta (Core)**: Manages system lifecycle, security auditing, and entry points.

## 🚀 Usage

### Prerequisites
*   Java (JDK 17+)
*   Clojure CLI

### Starting a Node

```bash
clojure -M -m mnemosyne.main --id node1 --port 9000
```

To form a cluster, provide peers:

```bash
clojure -M -m mnemosyne.main --id node2 --port 9001 --peers node1:9000
```

### Interactive Commands

Once the shell is active, you can manipulate the OS state:

*   **`fork <branch-name>`**: Creates a consistent snapshot of the entire system state (all Refs) into a new branch.
*   **`checkout <branch-name>`**: Switches the current execution context to the specified branch.
*   **`show`**: Displays the memory topology and branch structure.

## 🛡 Security Invariants

*   **Zero Dynamic Resolution**: The codebase contains strictly no `eval`, `read-string`, or runtime symbol resolution (verified by checks).
*   **Deterministic Serialization**: Object serialization is canonicalized to ensure consistent hashing across nodes.
