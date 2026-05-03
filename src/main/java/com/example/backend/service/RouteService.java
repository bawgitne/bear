package com.example.backend.service;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.backend.domain.CampusPlace;
import com.example.backend.domain.RouteEdge;
import com.example.backend.domain.RouteEdgePoint;
import com.example.backend.domain.RouteNode;
import com.example.backend.dto.RouteDtos.RouteEdgeResponse;
import com.example.backend.dto.RouteDtos.RoutePointResponse;
import com.example.backend.dto.RouteDtos.RouteRequest;
import com.example.backend.dto.RouteDtos.RouteResponse;
import com.example.backend.exception.BadRequestException;
import com.example.backend.exception.NotFoundException;
import com.example.backend.repository.CampusPlaceRepository;
import com.example.backend.repository.RouteEdgePointRepository;
import com.example.backend.repository.RouteEdgeRepository;
import com.example.backend.repository.RouteNodeRepository;

@Service
public class RouteService {

	private final CampusPlaceRepository places;
	private final RouteNodeRepository nodes;
	private final RouteEdgeRepository edges;
	private final RouteEdgePointRepository points;

	public RouteService(CampusPlaceRepository places, RouteNodeRepository nodes, RouteEdgeRepository edges,
			RouteEdgePointRepository points) {
		this.places = places;
		this.nodes = nodes;
		this.edges = edges;
		this.points = points;
	}

	public RouteResponse route(RouteRequest request) {
		CampusPlace origin = places.findById(request.originPlaceId())
				.orElseThrow(() -> new NotFoundException("Origin place not found"));
		CampusPlace destination = places.findById(request.destinationPlaceId())
				.orElseThrow(() -> new NotFoundException("Destination place not found"));
		if (!origin.getCampusId().equals(destination.getCampusId())) {
			throw new BadRequestException("Origin and destination must be in the same campus");
		}

		RouteNode start = anchorFor(origin.getId());
		RouteNode end = anchorFor(destination.getId());
		List<RouteEdge> campusEdges = edges.findByCampusIdAndMode(origin.getCampusId(), request.mode());
		List<RouteEdge> path = shortestPath(start.getId(), end.getId(), campusEdges);
		if (path.isEmpty()) {
			throw new NotFoundException("Route not found");
		}

		Map<String, List<RoutePointResponse>> pointsByEdge = points.findByEdgeIdInOrderByEdgeIdAscPointOrderAsc(
						path.stream().map(RouteEdge::getId).toList())
				.stream()
				.collect(Collectors.groupingBy(RouteEdgePoint::getEdgeId, LinkedHashMap::new,
						Collectors.mapping(point -> new RoutePointResponse(point.getLatitude(), point.getLongitude(),
								point.getMapX(), point.getMapY(), point.getFloorLabel()), Collectors.toList())));

		int distance = path.stream().mapToInt(RouteEdge::getDistanceMeters).sum();
		int seconds = path.stream().mapToInt(RouteEdge::getEstimatedSeconds).sum();
		List<RouteEdgeResponse> responseEdges = path.stream()
				.map(edge -> new RouteEdgeResponse(edge.getId(), edge.getFromNodeId(), edge.getToNodeId(),
						"Follow route edge " + edge.getId(), pointsByEdge.getOrDefault(edge.getId(), List.of())))
				.toList();
		return new RouteResponse(distance, seconds, responseEdges);
	}

	private RouteNode anchorFor(String placeId) {
		return nodes.findByPlaceId(placeId).stream()
				.filter(node -> "place_anchor".equals(node.getType()))
				.findFirst()
				.orElseThrow(() -> new NotFoundException("Route anchor not found for place"));
	}

	private List<RouteEdge> shortestPath(String startId, String endId, List<RouteEdge> routeEdges) {
		Map<String, List<Step>> graph = new HashMap<>();
		for (RouteEdge edge : routeEdges) {
			graph.computeIfAbsent(edge.getFromNodeId(), ignored -> new ArrayList<>()).add(new Step(edge, edge.getToNodeId()));
			if (edge.isBidirectional()) {
				graph.computeIfAbsent(edge.getToNodeId(), ignored -> new ArrayList<>()).add(new Step(edge, edge.getFromNodeId()));
			}
		}

		PriorityQueue<NodeCost> queue = new PriorityQueue<>(Comparator.comparingInt(NodeCost::cost));
		Map<String, Integer> distance = new HashMap<>();
		Map<String, Previous> previous = new HashMap<>();
		Set<String> visited = new HashSet<>();
		distance.put(startId, 0);
		queue.add(new NodeCost(startId, 0));

		while (!queue.isEmpty()) {
			NodeCost current = queue.poll();
			if (!visited.add(current.nodeId())) {
				continue;
			}
			if (current.nodeId().equals(endId)) {
				break;
			}
			for (Step step : graph.getOrDefault(current.nodeId(), List.of())) {
				int candidate = current.cost() + step.edge().getDistanceMeters();
				if (candidate < distance.getOrDefault(step.nextNodeId(), Integer.MAX_VALUE)) {
					distance.put(step.nextNodeId(), candidate);
					previous.put(step.nextNodeId(), new Previous(current.nodeId(), step.edge()));
					queue.add(new NodeCost(step.nextNodeId(), candidate));
				}
			}
		}

		if (!previous.containsKey(endId)) {
			return List.of();
		}
		ArrayDeque<RouteEdge> ordered = new ArrayDeque<>();
		String cursor = endId;
		while (!cursor.equals(startId)) {
			Previous prev = previous.get(cursor);
			ordered.addFirst(prev.edge());
			cursor = prev.nodeId();
		}
		return new ArrayList<>(ordered);
	}

	private record Step(RouteEdge edge, String nextNodeId) {
	}

	private record NodeCost(String nodeId, int cost) {
	}

	private record Previous(String nodeId, RouteEdge edge) {
	}
}
