extends Node3D


# Called when the node enters the scene tree for the first time.
const  G = 132712440211
const c = 300000
const SCALE_FACTOR = 0.75
@export var Mass = 1.0:
	set(value):
		Mass = value
		update_black_hole()

@onready var mesh_instance: MeshInstance3D = $Ring

func _ready() -> void:
	update_black_hole()
	
func update_black_hole() -> void:
	var radius = Mass*2*G/(c*c) * SCALE_FACTOR
	scale = Vector3(radius, radius, radius)
	print(radius)
	var target_mesh = mesh_instance
	if target_mesh and target_mesh.material_override is ShaderMaterial:
		target_mesh.material_override.set_shader_parameter("scale", radius)
