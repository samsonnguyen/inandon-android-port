"""Offline checks for indexing the private capture without exposing its payloads."""
import tempfile
import unittest
from pathlib import Path

from protocol_inventory import inventory, message_key


class ProtocolInventoryTests(unittest.TestCase):
    def test_connection_keys_are_redacted(self):
        self.assertEqual(message_key("client:0_test_address_secret"), ("client", "0"))
        self.assertEqual(message_key("client:99|test_address_secret"), ("client", "99"))

    def test_queue_message_omits_all_arguments(self):
        frame = "server:select_change:1:0:17|00016487|大海|张雨生|1|其他|2:00008507"
        self.assertEqual(message_key(frame), ("server", "select_change"))
        self.assertEqual(message_key("server:select_change:0:4::"), message_key(frame))
        self.assertIsNone(message_key("http://example.invalid/"))

    def test_bidirectional_evidence_and_multiple_frames_in_packet(self):
        with tempfile.TemporaryDirectory() as directory:
            folder = Path(directory)
            for name in ("Command", "WebRecv", "WebSend", "WebManager2"):
                (folder / (name + ".java")).write_text("", encoding="utf-8")
            log = folder / "log"
            log.write_text("send=client:mute\nmessages:server:cloud_progress:private\n")
            pdml = folder / "capture.xml"
            pdml.write_text('''<pdml><packet>
                <field name="tcp.srcport" show="8765"/>
                <field name="tcp.dstport" show="45678"/>
                <field name="websocket.payload.text" show="server:mute:0:0"/>
                <field name="websocket.payload.text" show="server:select_change:0:4::"/>
                </packet></pdml>''')
            result = inventory(folder, [log], [pdml])
            self.assertTrue(result["client", "mute"]["log"])
            self.assertFalse(result["server", "mute"]["log"])
            self.assertEqual(result["server", "mute"]["ports"], {"8765"})
            self.assertEqual(result["server", "select_change"]["ports"], {"8765"})
            self.assertEqual(result["server", "cloud_progress"]["ports"], set())
            self.assertNotIn("private", repr(result))


if __name__ == "__main__":
    unittest.main()
