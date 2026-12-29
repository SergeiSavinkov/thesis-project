#CONSIDER!

from pathlib import Path

from adjustText import adjust_text
import pandas as pd
import networkx as nx
import matplotlib.pyplot as plt
from matplotlib.ticker import MultipleLocator

PROJECT_DIR = Path(__file__).resolve().parent.parent
DATA_DIR = PROJECT_DIR / "data" / "mumford_0"

NODES_FILE = DATA_DIR / "nodes.csv"
LINKS_FILE = DATA_DIR / "links.csv"

def load_graph():
    nodes = pd.read_csv(NODES_FILE)
    links = pd.read_csv(LINKS_FILE)

    graph = nx.Graph()

    # Stations
    for _, row in nodes.iterrows():
        graph.add_node(str(row["id"]), lat=float(row["lat"]), lon=float(row["lon"]))

    for _, row in links.iterrows():
        graph.add_edge(str(row["from"]), str(row["to"]), weight=float(row["travel_time"]))

    return graph


def draw_graph(graph):

    positions = {
        node: (data["lon"], data["lat"])
        for node, data in graph.nodes(data=True)
    }

    plt.figure(figsize=(14, 10))

    nx.draw_networkx_edges(
        graph,
        positions,
        edge_color="blue",
        width=0.8,
        alpha=0.9
    )

    nx.draw_networkx_nodes(
        graph,
        positions,
        node_color="blue",
        node_size=20
    )

    plt.title(
        f"Initial Transport Network\n"
        f"Stations: {graph.number_of_nodes()}, "
        f"Connections: {graph.number_of_edges()}",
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

    # Explicitly enable tick marks and numeric labels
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

    output_file = Path(__file__).parent / "initial_graph.png"
    plt.savefig(output_file, dpi=300, bbox_inches="tight")

    print(f"Graph saved to: {output_file}")

    plt.show()

if __name__ == "__main__":
    graph = load_graph()

    for station_id in ["1", "19"]:
        print(station_id,graph.nodes[station_id])

    print("Stations:", graph.number_of_nodes())
    print("Connections:", graph.number_of_edges())

    draw_graph(graph)