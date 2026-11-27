from pathlib import Path
import re

NEW = """
    <!-- Family Emergency Plan (expanded) -->
    <string name="family_section_overview">Overview</string>
    <string name="family_section_members">Members</string>
    <string name="family_section_meetings">Meetings</string>
    <string name="family_section_communication">Communication</string>
    <string name="family_section_notes">Notes</string>
    <string name="family_overview_title">Plan overview</string>
    <string name="family_overview_completion">Plan completeness %1$d%% (%2$d of %3$d plan checkpoints)</string>
    <string name="family_overview_honesty">Completeness counts filled Family Emergency Plan fields only — not checklist or kit progress.</string>
    <string name="family_overview_members_count">%1$d household members saved on this device</string>
    <string name="family_overview_meetings_status">Primary and secondary meeting points</string>
    <string name="family_overview_comms_status">Out-of-area contact and how you will communicate</string>
    <string name="family_overview_notes_status">Medications, pets, access needs, and other notes</string>
    <string name="family_status_filled">Filled</string>
    <string name="family_status_needed">Needed</string>
    <string name="family_privacy_footnote">Stored only on this device. First72 does not upload this plan to Firebase or share it automatically.</string>
    <string name="family_members_help">Add household members manually. First72 does not read your device contacts.</string>
    <string name="family_members_empty">No members yet. Add the people in your household plan.</string>
    <string name="family_add_member">Add member</string>
    <string name="family_edit_member">Edit member</string>
    <string name="family_delete_member">Delete</string>
    <string name="family_delete_member_title">Delete member?</string>
    <string name="family_delete_member_body">This removes the member from the plan saved on this device. It does not change your phone contacts.</string>
    <string name="family_member_unnamed">Unnamed member</string>
    <string name="family_member_name">Name</string>
    <string name="family_member_relationship">Relationship</string>
    <string name="family_member_phone">Phone (optional)</string>
    <string name="family_member_notes">Notes (optional)</string>
    <string name="family_no_contacts_permission">Typed here only — no contacts permission is requested.</string>
    <string name="family_rel_self">Self</string>
    <string name="family_rel_spouse">Spouse / partner</string>
    <string name="family_rel_parent">Parent</string>
    <string name="family_rel_child">Child</string>
    <string name="family_rel_sibling">Sibling</string>
    <string name="family_rel_grandparent">Grandparent</string>
    <string name="family_rel_other">Other</string>
    <string name="family_meetings_help">Choose a primary and secondary meeting place. Coordinates are optional plain text — no maps API.</string>
    <string name="family_meeting_primary">Primary meeting point</string>
    <string name="family_meeting_secondary">Secondary meeting point</string>
    <string name="family_meeting_label">Label (for example: school gate)</string>
    <string name="family_meeting_address">Address or place description</string>
    <string name="family_meeting_notes">Notes</string>
    <string name="family_meeting_lat">Latitude (optional text)</string>
    <string name="family_meeting_lng">Longitude (optional text)</string>
    <string name="family_meeting_coords_help">Optional. Enter numbers yourself if useful. First72 does not open a map or fetch GPS here.</string>
    <string name="family_comms_help">Agree how you will check in after an emergency. First72 does not auto-dial or send SMS.</string>
    <string name="family_comms_out_name">Out-of-area contact name</string>
    <string name="family_comms_out_phone">Out-of-area contact phone</string>
    <string name="family_comms_method">Preferred method (text, call, radio…)</string>
    <string name="family_comms_school_work">School / work pickup notes</string>
    <string name="family_comms_other">Other communication instructions</string>
    <string name="family_no_auto_dial">Phone numbers are stored for your reference only — the app will not call or text for you from this screen.</string>
    <string name="family_notes_help">Medications, pets, mobility needs, access instructions, or anything your household should remember.</string>
    <string name="family_notes_label">Emergency notes</string>
"""

path = Path(r"c:\Users\90536\Desktop\First72\app\src\main\res\values\strings.xml")
text = path.read_text(encoding="utf-8")
text = re.sub(
    r'<string name="family_screen_subtitle">.*?</string>',
    '<string name="family_screen_subtitle">Offline household plan stored only on this device.</string>',
    text,
)
text = re.sub(
    r'<string name="home_link_family_subtitle">.*?</string>',
    '<string name="home_link_family_subtitle">Members, meeting points, and communication plan</string>',
    text,
)
if "family_section_overview" not in text:
    text = text.replace("</resources>", NEW + "\n</resources>")
path.write_text(text, encoding="utf-8")
print("patched EN", text.count("family_section_"))
