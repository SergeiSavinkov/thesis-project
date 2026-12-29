from pathlib import Path

import pandas as pd
import networkx as nx
import matplotlib.pyplot as plt
from matplotlib.ticker import MultipleLocator

PROJECT_DIR = Path(__file__).resolve().parent.parent
DATA_DIR = PROJECT_DIR / "data" / "mumford_0"

NODES_FILE = DATA_DIR / "nodes.csv"
LINKS_FILE = DATA_DIR / "links.csv"
CHANGES_FILE = PROJECT_DIR / "results" / "graph_changes.csv"

def get_edge_key(from_station, to_station):
    return tuple(sorted((str(from_station), str(to_station))))

def load_graph():
    nodes = pd.read_csv(NODES_FILE)
    links = pd.read_csv(LINKS_FILE)
    changes = pd.read_csv(CHANGES_FILE)

    graph = nx.Graph()

    for _, row in nodes.iterrows():
        graph.add_node(str(row["id"]), lat=float(row["lat"]), lon=float(row["lon"]))

    for _, row in links.iterrows():
        graph.add_edge(str(row["from"]), str(row["to"]), weight=float(row["travel_time"]))

    added_edges = []
    removed_edges = []

    for _, row in changes.iterrows():
        edge = (str(row["from"]), str(row["to"]))

        action = str(row["action"]).strip().upper()

        if action == "ADDED":
            added_edges.append(edge)

        else:
            removed_edges.append(edge)

    return graph, added_edges, removed_edges

def draw_optimized_graph(graph, added_edges, removed_edges):

    positions = {
        node: (data["lon"], data["lat"])
        for node, data in graph.nodes(data=True)
    }

    added_keys = {
        get_edge_key(u, v) for u, v in added_edges
    }

    removed_keys = {
        get_edge_key(u, v) for u, v in removed_edges
    }

    # Original connections that remain in the final graph
    blue_edges = [
        (u, v)
        for u, v in graph.edges()
        if get_edge_key(u, v) not in removed_keys
    ]

    # Calculate final number of active connections
    final_connection_count = (
        graph.number_of_edges()
        + len(added_keys)
        - len(removed_keys)
    )

    plt.figure(figsize=(14, 10))

    # Draw unchanged original connections in blue
    nx.draw_networkx_edges(
        graph,
        positions,
        edgelist=blue_edges,
        edge_color="blue",
        width=0.8,
        alpha=0.9
    )

    # Draw new connections in green
    nx.draw_networkx_edges(
        graph,
        positions,
        edgelist=added_edges,
        edge_color="green",
        width=1.8,
        alpha=1.0
    )

    # Draw removed connections in red
    nx.draw_networkx_edges(
        graph,
        positions,
        edgelist=removed_edges,
        edge_color="red",
        width=1.8,
        alpha=1.0
    )

    # Draw stations without labels
    nx.draw_networkx_nodes(
        graph,
        positions,
        node_color="blue",
        node_size=20
    )

    # Title
    plt.title(
        f"Optimized Transport Network\n"
        f"Stations: {graph.number_of_nodes()}, "
        f"Connections: {final_connection_count}",
        fontsize=14
    )

    plt.xlabel("x coordinate", fontsize=12)
    plt.ylabel("y coordinate", fontsize=12)

    ax = plt.gca()

    # Get coordinate ranges
    x_values = [pos[0] for pos in positions.values()]
    y_values = [pos[1] for pos in positions.values()]

    # Set axis limits with margins
    ax.set_xlim(min(x_values) - 1, max(x_values) + 1)
    ax.set_ylim(min(y_values) - 1, max(y_values) + 1)

    # Set tick interval to 2
    ax.xaxis.set_major_locator(MultipleLocator(2))
    ax.yaxis.set_major_locator(MultipleLocator(2))

    # Enable tick marks and numeric labels
    ax.tick_params(
        axis="both",
        which="major",
        bottom=True,
        left=True,
        labelbottom=True,
        labelleft=True,
        direction="out",
        length=6,
        width=1,
        labelsize=10
    )

    # Keep axis borders visible
    for spine in ax.spines.values():
        spine.set_visible(True)

    ax.set_aspect("equal", adjustable="box")
    ax.grid(False)

    plt.tight_layout()

    # Save image
    output_file = Path(__file__).parent / "optimized_graph.png"

    plt.savefig(
        output_file,
        dpi=300,
        bbox_inches="tight"
    )

    print(f"Optimized graph saved to: {output_file}")
    print("Stations:", graph.number_of_nodes())
    print("Original connections:", graph.number_of_edges())
    print("Added connections:", len(added_edges))
    print("Removed connections:", len(removed_edges))
    print("Final connections:", final_connection_count)

    plt.show()


if __name__ == "__main__":
    graph, added_edges, removed_edges = load_graph()

    draw_optimized_graph(
        graph,
        added_edges,
        removed_edges
    )
